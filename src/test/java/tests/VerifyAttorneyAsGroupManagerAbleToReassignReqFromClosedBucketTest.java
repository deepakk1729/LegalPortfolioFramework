package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AllocatorPage;
import pages.AttorneyPage;
import pages.LoginPage;

public class VerifyAttorneyAsGroupManagerAbleToReassignReqFromClosedBucketTest extends BaseTest {

    // Prerequisite: Create an allocation group and add yourself as Group manager
    // allocation group = Governance

    private final String requestId = "PTQMADE637";
    private final Dotenv dotenv = Dotenv.load();

    @Test
    public void loginAsAttorneyAndReassignReqFromClosedBucket() {

        String username = dotenv.get("ATTORNEY_EMAIL");
        String password = dotenv.get("ATTORNEY_PASSWORD");

        try {
            // Navigate to the platform
            driver.get(dotenv.get("PREPROD_LEGAL_INTAKE_PORTAL_URL"));

            // Login as Attorney
            LoginPage login = new LoginPage(driver);
            login.login(username, password);

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Login failed: " + e.getMessage());
        }

        AttorneyPage attorneyPage = new AttorneyPage(driver);

        try {
            attorneyPage.openClosedTab();

            attorneyPage.searchRequestId(requestId);

            attorneyPage.handleNoRecordsModal();

            attorneyPage.clickEdit();

            attorneyPage.changeAssignee("Unassigned");

            attorneyPage.saveChanges();


            System.out.println("Reassign of request from closed bucket successful!! ");


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Reassign of request from closed bucket failed" + e.getMessage());
        }

    }
}
