package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.AllocatorPage;
import pages.LoginPage;

public class VerifyAdminReassignReqFromAllocatedBucketTest extends BaseTest {

    @Test
    public void verifyAdminReassignRequestFromAllocatedBucket() {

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
            // Navigate to Allocated tab
            adminPage.openAllocatedTab();

            // Open the first request
            adminPage.openFirstRequest();

            // Click edit button
            adminPage.clickEdit();

            // Change assignee
            adminPage.changeAssignee("Auto-Assign");

            // Save changes
            adminPage.saveChanges();


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Admin reassign actions failed: " + e.getMessage());
        }
    }
}
