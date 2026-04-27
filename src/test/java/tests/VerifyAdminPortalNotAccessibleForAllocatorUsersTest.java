package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.LoginPage;

public class VerifyAdminPortalNotAccessibleForAllocatorUsersTest extends BaseTest {

    @Test
    public void verifyAdminPortalNotAccessibleForAllocatorUsers() {

        Dotenv dotenv = Dotenv.load();
        String username = dotenv.get("ALLOCATOR_EMAIL");
        String password = dotenv.get("ALLOCATOR_PASSWORD");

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

        // Validation
        boolean isAdminPortalAccessible = false;

        if (adminPage.getLoggedInUserRole().equals("Admin")) {
            isAdminPortalAccessible = true;
        }

        // Assertion
        Assert.assertFalse(isAdminPortalAccessible, "Admin portal should NOT be accessible for this user");

    }
}
