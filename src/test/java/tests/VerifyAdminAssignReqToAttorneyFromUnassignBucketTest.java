package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.LoginPage;

public class VerifyAdminAssignReqToAttorneyFromUnassignBucketTest extends BaseTest {

    @Test
    public void verifyAdminAssignRequestToAttorneyFromUnassignBucket() {

        Dotenv dotenv = Dotenv.load();
        String username = dotenv.get("ADMIN_EMAIL");
        String password = dotenv.get("ADMIN_PASSWORD");

        try {
            // Navigate to the platform
            driver.get("https://intake-allocation.internal.preproduction.smp.bcg.com/?tab=Allocated");

            // Login as Allocator
            LoginPage login = new LoginPage(driver);
            login.login(username, password);

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Login failed: " + e.getMessage());
        }

        AdminPage adminPage = new AdminPage(driver);

        try {
            // Navigate to Unassigned tab
            adminPage.openUnassignedTab();

            // Open the first request
            adminPage.openFirstRequest();

            // Click edit button
            adminPage.clickEdit();

            // Change assignee
            adminPage.changeAssignee("Unassigned");

            // Save changes
            adminPage.saveChanges();


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Admin actions failed: " + e.getMessage());
        }
    }
}
