package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.LoginPage;

import java.util.Arrays;

public class VerifyAdminPortalAddMultipleGroupManagersToAllocationGroupTest extends BaseTest {

    @Test
    public void verifyAdminPortalAddMultipleGroupManagersToAllocationGroup() {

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
            // Navigate to AdminPortal section
            adminPage.openAdminPortal();

            // open allocation group section
            adminPage.openAllocationGroup();

            // edit an allocation group (add multiple group manager)
            adminPage.addGroupManagerToAllocationGroup( Arrays.asList("Deepak Kumar", "Ashfaque Mohammed", "John Doe"));



        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Admin actions failed: " + e.getMessage());
        }
    }
}
