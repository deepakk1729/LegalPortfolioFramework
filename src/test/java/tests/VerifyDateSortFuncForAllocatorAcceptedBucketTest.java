package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AllocatorPage;
import pages.LoginPage;

public class VerifyDateSortFuncForAllocatorAcceptedBucketTest extends BaseTest {

    @Test
    public void verifyDateSortFuncForAllocatorAcceptedBucket() {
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
            // Navigate to Accepted tab
            allocatorPage.openAcceptedTab();

            allocatorPage.sortByDateDesc();

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Allocator actions failed: " + e.getMessage());
        }
    }
}
