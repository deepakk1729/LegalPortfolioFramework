package tests;

import base.BaseTest;
import com.microsoft.graph.models.Message;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.LoginPage;
import utils.EmailUtil.InboxPoller;
import utils.EmailUtil.ReadInbox;
import utils.EmailUtil.SendMail;

import java.time.OffsetDateTime;

public class VerifyEmailToGroupManagerWhenAllAttorneyDeclinedReqTest extends BaseTest {
    public static Dotenv dotenv = Dotenv.load();

    private static OffsetDateTime sendTime;

    private static String requestId;
    private static Message newEmail;

    private static final String senderEmail = dotenv.get("ATTORNEY_EMAIL");
    private static final String recipientEmail = dotenv.get("PREPROD_LEGAL_INTAKE_EMAIL");


    @Test
    public void CreateNewManualReqAssignToGroupFromPortal() {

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

            // form fields
            adminPage.enterRequesterName("Deepak Kumar");
            adminPage.enterRequesterEmail("deepak.kumar@bcg.com");
            adminPage.selectRequesterRegion("AP");
            adminPage.selectRequesterType("Governance");
            adminPage.selectRequesterLanguage("English");
            adminPage.selectAssignee("Unassigned");
            adminPage.enterRequesterSubject("testing functions");
            adminPage.selectRequesterPriority("Urgent");
            adminPage.enterRequesterDescription("Test for automation...");

            SendMail mailer = new SendMail();
            sendTime = OffsetDateTime.now();

            // click submit button
            adminPage.clickSubmit();


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Admin actions failed: " + e.getMessage());
        }
    }

    @Test(dependsOnMethods = {"CreateNewManualReqAssignToGroupFromPortal"})
    public void verifyGroupManagerReceivedRequestCreatedMailNotification() {

        // Wait and poll for new email
        InboxPoller poller = new InboxPoller();
        newEmail = poller.waitForNewEmail(senderEmail, recipientEmail, sendTime);

        // Read and extract Request ID
        ReadInbox reader = new ReadInbox();
        requestId = reader.extractRequestIdFromMessage(newEmail);
        System.out.println("Request ID: " + requestId);

        System.out.println("Request creation notification is successfully received by the Group Manager.");
    }

    @Test(dependsOnMethods = {"verifyGroupManagerReceivedRequestCreatedMailNotification"})
    public void verifyGroupManagerReceivedRequestDeclinedMailNotification() {

        // Wait and poll for new email
        InboxPoller poller = new InboxPoller();
        newEmail = poller.waitForSecondEmail(senderEmail, recipientEmail, sendTime, "Request Declined");

        // Read and extract Request ID
        ReadInbox reader = new ReadInbox();
        Assert.assertTrue(
                requestId != null &&
                        requestId.equalsIgnoreCase(reader.extractRequestIdFromMessage(newEmail)),
                "Request ID does not match!"
        );

        System.out.println("Request decline notification is successfully received by the Group Manager.");
    }

    @Test(dependsOnMethods = {"verifyGroupManagerReceivedRequestDeclinedMailNotification"})
    public void verifyEmailSubjectAndBody() {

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
