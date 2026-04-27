package base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {
    public WebDriver driver;

    @BeforeMethod
    public void setUp() {
        try {
//            System.setProperty("webdriver.chrome.driver", "C:/Program Files/WebDriver/chromedriver.exe");
            WebDriverManager.chromedriver().clearDriverCache().setup();
            driver = new ChromeDriver();
            driver.manage().window().maximize();

        } catch (Exception e) {
            System.err.println("Failed to initialize ChromeDriver");
            e.printStackTrace();

            throw new SkipException("Skipping test due to WebDriver setup failure");
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        try {
            if (driver != null) {
                driver.quit();
            }
        } catch (Exception e) {
            System.err.println("Error occurred while quitting the browser");
            e.printStackTrace();
        }
    }
}
