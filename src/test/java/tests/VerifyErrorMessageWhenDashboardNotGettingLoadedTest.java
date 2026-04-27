package tests;

import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;

import java.time.Duration;


public class VerifyErrorMessageWhenDashboardNotGettingLoadedTest extends BaseTest {

    @Test
    public void verifyErrorWhenDashboardNotLoaded() {

        Dotenv dotenv = Dotenv.load();
        String username = dotenv.get("ADMIN_EMAIL");
        String password = dotenv.get("ADMIN_PASSWORD");

        try {
            // Navigate to the platform
            driver.get("https://intake-allocation.internal.preproduction.smp.bcg.com/?tab=Allocated");

            // Login as Admin
            LoginPage login = new LoginPage(driver);
            login.login(username, password);

            // Wait for dashboard
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//table") // dashboard main element
            ));

            System.out.println("Dashboard loaded successfully");

        } catch (TimeoutException e) {
            System.out.println("Dashboard not loaded → validating error UI");

            // Validate error
            boolean isErrorVisible = driver.getPageSource().contains("Something went wrong")
                    || driver.getPageSource().contains("Error")
                    || driver.getPageSource().contains("Try again");

            Assert.assertTrue(isErrorVisible,
                    "No error message shown when dashboard failed to load");
        }
    }
}
