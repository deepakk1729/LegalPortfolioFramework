package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AttorneyPage;
import pages.LoginPage;

public class VerifyAttorneyNotAbleToReassignReqAssignedToSelfFromAllocatedBucketTest extends BaseTest {

    @Test
    public void verifyAttorneyNotAbleToReassignReqAssignedToSelfFromAllocatedBucket() {

        Dotenv dotenv = Dotenv.load();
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

            // Open the first request
            attorneyPage.openFirstRequest();

            // Click edit button
            attorneyPage.clickEdit();

            // Validate assignee is disabled
            boolean isDisabled = attorneyPage.isAssigneeDisabled();
            Assert.assertTrue(isDisabled, "Assignee field should be disabled but it's editable");

            // Save changes
            attorneyPage.saveChanges();

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Attorney actions failed: " + e.getMessage());
        }
    }
}
