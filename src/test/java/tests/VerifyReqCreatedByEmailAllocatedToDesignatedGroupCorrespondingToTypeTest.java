package tests;

import base.BaseTest;
import com.microsoft.graph.models.Message;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AllocatorPage;
import pages.LoginPage;
import utils.EmailUtil.InboxPoller;
import utils.EmailUtil.ReadInbox;
import utils.EmailUtil.SendMail;

import java.time.OffsetDateTime;

public class VerifyReqCreatedByEmailAllocatedToDesignatedGroupCorrespondingToTypeTest extends BaseTest {

    public static Dotenv dotenv = Dotenv.load();

    private static OffsetDateTime sendTime;
    private static String requestId;

    private static final String senderEmail = dotenv.get("ATTORNEY_EMAIL");
    private static final String recipientEmail = dotenv.get("PREPROD_LEGAL_INTAKE_EMAIL");

    // Eg.
    // Will create NRL request and confirm whether the assignee is CX or not

    @Test
    public void createNRLRequest() {

        SendMail mailer = new SendMail();
        sendTime = OffsetDateTime.now();

        String subject = "Test Email Trigger: For Testing Email form";
        String bodyText = "Creating NRL Request For Testing";

        mailer.sendMail(senderEmail, recipientEmail, subject, bodyText);
    }

    @Test(dependsOnMethods = {"createNRLRequest"})
    public void fetchRequestIDFromEmail() {

        // Wait and poll for new email
        InboxPoller poller = new InboxPoller();
        Message newEmail = poller.waitForNewEmail(senderEmail, recipientEmail, sendTime);

        // Read and extract Request ID
        ReadInbox reader = new ReadInbox();
        requestId = reader.extractRequestIdFromMessage(newEmail);
        System.out.println("Request ID: " + requestId);

    }

    @Test(dependsOnMethods = {"fetchRequestIDFromEmail"})
    public void loginIntoDashboardAndVerifyRequest() {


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

            String assigneeName = allocatorPage.extractAssigneeName();
            Assert.assertEquals(assigneeName, "CX", "Assignee is not CX");

            System.out.println("Assignee name of the created NRL request has been successfully verified.");




        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Verification of NRL request failed: " + e.getMessage());
        }


    }
}
