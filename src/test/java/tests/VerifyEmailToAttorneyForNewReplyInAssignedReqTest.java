package tests;

import base.BaseTest;
import com.microsoft.graph.models.Message;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AllocatorPage;
import pages.LoginPage;
import utils.BasicUtil;
import utils.EmailUtil.InboxPoller;
import utils.EmailUtil.ReadInbox;
import utils.EmailUtil.SendMail;

import java.time.OffsetDateTime;
import java.util.List;

public class VerifyEmailToAttorneyForNewReplyInAssignedReqTest extends BaseTest {

    public static Dotenv dotenv = Dotenv.load();

    private static OffsetDateTime sendTime;
    private static Message newEmail;

    private static String requestId;

    private static final String senderEmail = dotenv.get("ATTORNEY_EMAIL");
    private static final String recipientEmail = dotenv.get("PREPROD_LEGAL_INTAKE_EMAIL");

    @Test
    public void createNRLRequest() {

        SendMail mailer = new SendMail();
        sendTime = OffsetDateTime.now();

        String subject = "Test Email Trigger: For Testing Email form";
        String bodyText = "Creating NRL Request For Testing";

        mailer.sendMail(senderEmail, recipientEmail, subject, bodyText);
    }

    @Test(dependsOnMethods = {"createNRLRequest"})
    public void fetchRequestIDFromOriginalRequestEmail() {

        // Wait and poll for new email
        InboxPoller poller = new InboxPoller();
        newEmail = poller.waitForNewEmail(senderEmail, recipientEmail, sendTime);

        // Read and extract Request ID
        ReadInbox reader = new ReadInbox();
        requestId = reader.extractRequestIdFromMessage(newEmail);
        System.out.println("Request ID: " + requestId);

    }

    @Test(dependsOnMethods = {"fetchRequestIDFromOriginalRequestEmail"})
    public void verifyRequestAndReplyBack() {

        String username = dotenv.get("ALLOCATOR_EMAIL");
        String password = dotenv.get("ALLOCATOR_PASSWORD");

        try {
            // Navigate to the platform
            driver.get(dotenv.get("PREPROD_LEGAL_INTAKE_PORTAL_URL"));

            // Login as Allocator
            LoginPage login = new LoginPage(driver);
            login.login(username, password);

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Login failed: " + e.getMessage());
        }

        AllocatorPage allocatorPage = new AllocatorPage(driver);

        try {
            allocatorPage.openAllocatedTab();

            allocatorPage.searchRequestId(requestId);

            allocatorPage.handleNoRecordsModal();

            assert senderEmail != null;
            String senderName = BasicUtil.extractNameFromEmail(senderEmail);
            String message = "Hello " + senderName + ",\n\n" +
                    "A new reply has been posted on Request (" + requestId + ") .\n\n" +
                    "From: Poly James\n\n" +
                    "Please review at your earliest convenience:\n\n" +
                    "Thank you,\n" +
                    "Intake AI";

            String cc1 = dotenv.get("ALLOCATOR_EMAIL");
            allocatorPage.replyBackToRequest(message, List.of(cc1));

            sendTime = OffsetDateTime.now();


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Verification of request failed: " + e.getMessage());
        }
    }

    @Test(dependsOnMethods = {"verifyRequestAndReplyBack"})
    public void verifyReplyReceivedByAttorney() {

        // Wait and poll for new email
        InboxPoller poller = new InboxPoller();
        newEmail = poller.waitForNewEmail(senderEmail, recipientEmail, sendTime);

        // Read and extract Request ID
        ReadInbox reader = new ReadInbox();
        Assert.assertTrue(
                requestId != null &&
                        requestId.equalsIgnoreCase(reader.extractRequestIdFromMessage(newEmail)),
                "Request ID does not match!"
        );

        System.out.println("Reply successfully received by the attorney");


    }

    @Test(dependsOnMethods = {"verifyReplyReceivedByAttorney"})
    public void verifyEmailSubjectAndBody(){

        ReadInbox reader = new ReadInbox();

        System.out.println("Accessing subject and body....");
        System.out.println();

        // Extract Subject
        String subject = reader.extractSubjectFromMessage(newEmail);
        System.out.println("-----------------Subject------------------");
        System.out.println(subject);

        System.out.println();

        // Extract Body
        String body = reader.extractBodyFromMessage(newEmail);
        System.out.println("------------------Body-----------------");
        System.out.println(body);

    }
}
