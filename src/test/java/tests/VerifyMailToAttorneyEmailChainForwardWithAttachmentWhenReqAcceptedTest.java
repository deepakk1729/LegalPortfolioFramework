package tests;

import base.BaseTest;
import com.microsoft.graph.models.Message;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttorneyPage;
import pages.LoginPage;
import utils.EmailUtil.InboxPoller;
import utils.EmailUtil.ReadInbox;
import utils.EmailUtil.SendMail;
import utils.EmailUtil.WriteMail;

import java.time.OffsetDateTime;

public class VerifyMailToAttorneyEmailChainForwardWithAttachmentWhenReqAcceptedTest extends BaseTest {

    public static Dotenv dotenv = Dotenv.load();

    private static OffsetDateTime sendTime;
    private static Message newEmail;

    private static String requestId;
    private static final String expectedRequestType = "NRL";
    private static final String attachmentFilePath = dotenv.get("MailAttachmentFilePath");

    private static final String senderEmail = dotenv.get("ATTORNEY_EMAIL");
    private static final String recipientEmail = dotenv.get("PREPROD_LEGAL_INTAKE_EMAIL");

    @Test
    public void createRequestWithAttachment() {

        SendMail mailer = new SendMail();
        sendTime = OffsetDateTime.now();

        String subject = "Test Email Trigger: For Testing Email form";
        String bodyText = "Creating " + expectedRequestType + " Request For Testing";

        mailer.sendMailWithAttachment(senderEmail, recipientEmail, subject, bodyText, attachmentFilePath);
    }

    @Test(dependsOnMethods = {"createRequestWithAttachment"})
    public void fetchRequestIDFromEmail() {

        // Wait and poll for new email
        InboxPoller poller = new InboxPoller();
        newEmail = poller.waitForNewEmail(senderEmail, recipientEmail, sendTime);

        // Read and extract Request ID
        ReadInbox reader = new ReadInbox();
        requestId = reader.extractRequestIdFromMessage(newEmail);
        System.out.println("Request ID: " + requestId);

    }

    @Test(dependsOnMethods = {"fetchRequestIDFromEmail"})
    public void replyBackToRequestMail(){
        try {
            WriteMail writeMail = new WriteMail();

            String replyText = "This is an automated reply from test";

            writeMail.replyToMail(senderEmail, newEmail, replyText);

            System.out.println("Reply sent successfully for Request ID: " + requestId);

        } catch (Exception e) {
            Assert.fail("Couldn't able to reply to email", e);
        }
    }

    @Test(dependsOnMethods = {"replyBackToRequestMail"})
    public void acceptRequestCreatedAsAttorney(){

        String username = dotenv.get("ATTORNEY_EMAIL");
        String password = dotenv.get("ATTORNEY_PASSWORD");

        try {
            // Navigate to the platform
            driver.get("https://intake-allocation.internal.preproduction.smp.bcg.com/?tab=Allocated");

            // Login as Attorney
            LoginPage login = new LoginPage(driver);
            login.login(username, password);

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Login failed: " + e.getMessage());
        }

        AttorneyPage attorneyPage = new AttorneyPage(driver);

        try {
            // Navigate to Allocated tab
            attorneyPage.openAllocatedTab();

            // date sort
            attorneyPage.sortByDateDesc();

            // Search and Open the request
            attorneyPage.searchRequestId(requestId);
            attorneyPage.handleNoRecordsModal();

            // wait some time
            Thread.sleep(3000);

            // Accept the request
            attorneyPage.acceptRequest();

            // record send time
            sendTime = OffsetDateTime.now();

            // wait some time
            Thread.sleep(3000);

            System.out.println("Attorney successfully accepted the request.");


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Attorney actions failed: " + e.getMessage());
        }
    }

    @Test(dependsOnMethods = {"acceptRequestCreatedAsAttorney"})
    public void verifyAttorneyReceivedRequestAcceptedMailNotification() {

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

        System.out.println("Request Acceptance notification is successfully received by the requester.");
    }
}
