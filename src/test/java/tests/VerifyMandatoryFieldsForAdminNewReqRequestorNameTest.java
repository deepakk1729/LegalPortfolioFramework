package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.LoginPage;

public class VerifyMandatoryFieldsForAdminNewReqRequestorNameTest extends BaseTest {

    @Test
    public void verifyMandatoryFieldsForAdminNewReqRequestorName() {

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

            adminPage.enterRequesterEmail("deepak.kumar@bcg.com");
            adminPage.selectRequesterRegion("AP");
            adminPage.selectRequesterType("NRL");
            adminPage.selectRequesterLanguage("English");
            adminPage.selectAssignee("Unassigned");
            adminPage.enterRequesterSubject("testing functions");
            adminPage.selectRequesterPriority("Medium");
            adminPage.enterRequesterDescription("Test for automation...");

            // click submit button
            adminPage.clickSubmit();

            // check for validation error msg
            String actualError = adminPage.checkValidationError();

            Assert.assertEquals(
                    actualError,
                    "Requester Name is required",
                    "Validation message mismatch"
            );


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Admin actions failed: " + e.getMessage());
        }
    }
}
