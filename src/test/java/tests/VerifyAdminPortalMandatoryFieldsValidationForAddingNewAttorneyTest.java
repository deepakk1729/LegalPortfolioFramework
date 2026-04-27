package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.LoginPage;

public class VerifyAdminPortalMandatoryFieldsValidationForAddingNewAttorneyTest extends BaseTest {

    @Test
    public void verifyAdminPortalMandatoryFieldsValidationForAddingNewAttorney() {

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

            // open legal team member section
            adminPage.openLegalTeamMember();

            // add new legal team member
            // (left 1 Mandatory field empty, save the form)
            adminPage.addNewLegalTeamMember("423795", "", "man", "test.man@bcg.com", "Deepak Kumar", "AP", "ACC - Bengaluru", "English", "test123");

            // capture the validation msg
            adminPage.checkForLegalTeamFormValidationMsg();



        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Admin actions failed: " + e.getMessage());
        }
    }
}
