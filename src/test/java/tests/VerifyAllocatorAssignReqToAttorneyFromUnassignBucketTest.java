package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AllocatorPage;
import pages.LoginPage;

public class VerifyAllocatorAssignReqToAttorneyFromUnassignBucketTest extends BaseTest {

    @Test
    public void verifyAllocatorAssignRequestToAttorneyFromUnassignBucket() {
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

        AllocatorPage allocatorPage = new AllocatorPage(driver);

        try {
            // Navigate to Unassigned tab
            allocatorPage.openUnassignedTab();

            // Open the first request
            allocatorPage.openFirstRequest();

            // Click edit button
            allocatorPage.clickEdit();

            // Change assignee
            allocatorPage.changeAssignee("Unassigned");

            // Save changes
            allocatorPage.saveChanges();


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Allocator actions failed: " + e.getMessage());
        }
    }
}
