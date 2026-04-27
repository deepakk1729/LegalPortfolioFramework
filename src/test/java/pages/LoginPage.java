package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class LoginPage {
    private final WebDriverWait wait;
    public final WebDriver driver;

    private final By emailField = By.xpath("//input[@name='identifier']");
    private final By nextButton = By.xpath("//form//input[@type='submit']");
    private final By passwordField = By.name("credentials.passcode");
    private final By verifyButton = By.xpath("//input[@type='submit']");

    private final By loginError = By.xpath("//div[@data-se='o-form-error-container']//p");

    public LoginPage(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.driver = driver;
    }

    public void enterUsername(String username) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(emailField))
                    .sendKeys(username);
        } catch (TimeoutException e) {
            throw new RuntimeException("Username field not visible", e);
        }
    }

    public void clickNext() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(nextButton))
                    .click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Next button not clickable", e);
        }
    }

    public void enterPassword(String password) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField))
                    .sendKeys(password);
        } catch (TimeoutException e) {
            throw new RuntimeException("Password field not visible", e);
        }
    }

    public void clickVerify() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(verifyButton))
                    .click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Verify button not clickable", e);
        }
    }

    public void waitForSuccessfulLogin() {
        try {
            wait.until(ExpectedConditions.urlContains("smp.bcg.com"));
        } catch (TimeoutException e) {
            throw new RuntimeException("Login failed: dashboard URL not loaded", e);
        }
    }

    public void login(String username, String password) {

        enterUsername(username);
        clickNext();
        enterPassword(password);
        clickVerify();

        waitForSuccessfulLogin();


    }

}
