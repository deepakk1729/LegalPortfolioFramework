package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AllocatorPage;
import pages.LoginPage;

public class VerifyAllocatorCloseReqFromUnassignBucketTest extends BaseTest {

    @Test
    public void verifyAllocatorCloseRequestFromUnassignBucket() {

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

        try{
            // Navigate to Unassigned tab
            allocatorPage.openUnassignedTab();

            // Open the first request
            allocatorPage.openFirstRequest();

            // Close the request
            allocatorPage.closeRequest();


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Allocator close actions failed: " + e.getMessage());
        }
    }
}
