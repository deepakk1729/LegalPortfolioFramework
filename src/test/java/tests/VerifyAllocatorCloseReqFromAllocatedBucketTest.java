package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AllocatorPage;
import pages.LoginPage;

public class VerifyAllocatorCloseReqFromAllocatedBucketTest extends BaseTest {

    @Test
    public void verifyAllocatorCloseRequestFromAllocatedBucket() {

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
            // Navigate to Allocated tab
            allocatorPage.openAllocatedTab();

            // Open the first request
            allocatorPage.openFirstRequest();

            // Click close button
            allocatorPage.closeRequest();

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Test failed: " + e.getMessage());
        }
    }
}
