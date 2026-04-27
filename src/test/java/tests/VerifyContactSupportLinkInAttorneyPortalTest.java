package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttorneyPage;
import pages.LoginPage;

public class VerifyContactSupportLinkInAttorneyPortalTest extends BaseTest {

    @Test
    public void verifyContactSupportLinkInAttorneyPortal() {
        Dotenv dotenv = Dotenv.load();
        String username = dotenv.get("ATTORNEY_EMAIL");
        String password = dotenv.get("ATTORNEY_PASSWORD");

        try {
            // Navigate to the platform
            driver.get("https://intake-allocation.internal.preproduction.smp.bcg.com/?tab=Allocated");

            // Login as attorney
            LoginPage login = new LoginPage(driver);
            login.login(username, password);

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Login failed: " + e.getMessage());
        }

        AttorneyPage attorneyPage = new AttorneyPage(driver);

        try {
            // Navigate to contact support
            attorneyPage.navigateToContactSupport();

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Attorney actions failed: " + e.getMessage());
        }
    }
}
