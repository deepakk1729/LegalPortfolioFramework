package tests;

import base.BaseTest;
import com.microsoft.graph.models.Message;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.AttorneyPage;
import pages.LoginPage;
import utils.BasicUtil;
import utils.EmailUtil.InboxPoller;
import utils.EmailUtil.ReadInbox;

import java.time.OffsetDateTime;

public class VerifyEmailToRequesterOnReqAcceptedByAttorneyTest extends BaseTest {

    public static Dotenv dotenv = Dotenv.load();

    private static OffsetDateTime sendTime;

    private static String requestId;
    private static Message newEmail;

    private static final String senderEmail = dotenv.get("ATTORNEY_EMAIL");
    private static final String recipientEmail = dotenv.get("PREPROD_LEGAL_INTAKE_EMAIL");

    @Test
    public void createRequestAndAssignToAttorney() {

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
            adminPage.selectAssignee("Deepak Kumar");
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

    @Test(dependsOnMethods = {"createRequestAndAssignToAttorney"})
    public void verifyRequesterReceivedMailNotification() {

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
    public void verifyRequesterReceivedRequestAcceptedMailNotification() {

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


    @Test(dependsOnMethods = {"verifyRequesterReceivedRequestAcceptedMailNotification"})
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