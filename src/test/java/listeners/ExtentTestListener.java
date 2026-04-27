package listeners;

import base.BaseTest;
import com.aventstack.extentreports.*;
import org.openqa.selenium.WebDriver;
import org.testng.*;
import utils.ExtentManager;
import utils.ScreenshotUtil;

public class ExtentTestListener implements ITestListener {

    private static ExtentReports extent = ExtentManager.getExtent();
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    @Override
    public void onTestStart(ITestResult result) {
        try {
            ExtentTest extentTest =
                    extent.createTest(result.getMethod().getMethodName());
            test.set(extentTest);
        } catch (Exception e) {
            System.err.println("Failed to start Extent test");
            e.printStackTrace();
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (test.get() != null) {
            test.get().pass("Test passed");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (test.get() != null) {
            test.get().fail(result.getThrowable());
        }

        try {
            Object testInstance = result.getInstance();

            if (testInstance instanceof BaseTest) {
                WebDriver driver = ((BaseTest) testInstance).driver;

                if (driver != null) {
                    String screenshotPath = ScreenshotUtil.capture(
                            driver, result.getMethod().getMethodName());

                    if (test.get() != null && screenshotPath != null) {
                        test.get().addScreenCaptureFromPath(screenshotPath);
                    }
                } else {
                    System.err.println("Driver is null. Screenshot not captured.");
                }
            } else {
                System.err.println("Test class does not extend BaseTest.");
            }

        } catch (Exception e) {
            System.err.println("Failed to capture screenshot on test failure");
            e.printStackTrace();
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (test.get() != null) {
            test.get().skip("Test skipped: " + result.getSkipCausedBy());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        try {
            extent.flush();
        } catch (Exception e) {
            System.err.println("Failed to flush Extent report");
            e.printStackTrace();
        }
    }
}
