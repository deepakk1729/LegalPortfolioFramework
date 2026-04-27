package tests;

import base.BaseTest;
import com.microsoft.graph.models.Message;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.LoginPage;
import utils.BasicUtil;
import utils.EmailUtil.InboxPoller;
import utils.EmailUtil.ReadInbox;
import utils.EmailUtil.WriteMail;

import java.time.OffsetDateTime;

public class VerifyReplyForReqCreatedManuallyTest extends BaseTest {
    public static Dotenv dotenv = Dotenv.load();

    private static OffsetDateTime sendTime;

    private static String requestId;
    private static Message newEmail;

    private static final String senderEmail = dotenv.get("ATTORNEY_EMAIL");
    private static final String recipientEmail = dotenv.get("PREPROD_LEGAL_INTAKE_EMAIL");

    @Test
    public void createRequestManually() {

        Dotenv dotenv = Dotenv.load();
        String username = dotenv.get("ADMIN_EMAIL");
        String password = dotenv.get("ADMIN_PASSWORD");

        try {
            // Navigate to the platform
            driver.get("https://intake-allocation.internal.preproduction.smp.bcg.com/?tab=Allocated");

            // Login as Admin
            LoginPage login = new LoginPage(driver);
            login.login(username, password);

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Login failed: " + e.getMessage());
        }

        AdminPage adminPage = new AdminPage(driver);

        try {
            // click New Request link
            adminPage.clickNewRequest();

            assert senderEmail != null;
            String senderName = BasicUtil.extractNameFromEmail(senderEmail);

            // form fields
            adminPage.enterRequesterName(senderName);
            adminPage.enterRequesterEmail(senderEmail);
            adminPage.selectRequesterRegion("AP");
            adminPage.selectRequesterType("NRL");
            adminPage.selectRequesterLanguage("English");
            adminPage.selectAssignee("CX");
            adminPage.enterRequesterSubject("testing functions");
            adminPage.selectRequesterPriority("Medium");
            adminPage.enterRequesterDescription("Test for automation...");

            // click submit button
            adminPage.clickSubmit();

            // open allocated tab
            adminPage.openAllocatedTab();

            // wait some time
            Thread.sleep(3000);

            // date sort
            adminPage.sortByDateDesc();

            // open first request
            adminPage.openFirstRequest();

            // record send time
            sendTime = OffsetDateTime.now();

            // Now extract requestId
            requestId = adminPage.extractRequestId();


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Admin actions failed: " + e.getMessage());
        }
    }

    @Test(dependsOnMethods = {"createRequestManually"})
    public void verifyRequesterReceivedMailNotification(){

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

        System.out.println("Request notification is successfully received by the requester.");
    }

    @Test(dependsOnMethods = {"verifyRequesterReceivedMailNotification"})
    public void replyBackToRequestMailNotification(){
        try {
            WriteMail writeMail = new WriteMail();

            String replyText = "This is an automated reply from test";

            writeMail.replyToMail(senderEmail, newEmail, replyText);

            System.out.println("Reply sent successfully for Request ID: " + requestId);

        } catch (Exception e) {
            Assert.fail("Couldn't able to reply to email", e);
        }
    }
}
