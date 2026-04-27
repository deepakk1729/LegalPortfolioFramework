package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.LoginPage;

public class VerifyErrorPageUIForUnauthorizedLoginTest extends BaseTest {

    @Test
    public void verifyUnauthorizedLogin() {

        Dotenv dotenv = Dotenv.load();
        String username = dotenv.get("ADMIN_EMAIL");
        // provide wrong password
        String password = dotenv.get("ATTORNEY_PASSWORD");

        try {
            // Navigate to the platform
            driver.get("https://intake-allocation.internal.preproduction.smp.bcg.com/?tab=Allocated");

            // Login as Admin
            LoginPage login = new LoginPage(driver);
            login.login(username, password);

        } catch (RuntimeException e) {
            Assert.assertTrue(
                    e.getMessage().contains("Unable to sign in"),
                    "Expected error message not found"
            );

            System.out.println("Error message validated successfully");
        }
    }
}
