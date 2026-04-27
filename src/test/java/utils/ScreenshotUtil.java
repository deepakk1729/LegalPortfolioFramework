package utils;

import org.openqa.selenium.*;
import java.io.File;
import java.nio.file.*;

public class ScreenshotUtil {

    public static String capture(WebDriver driver, String testName) {
        TakesScreenshot ts = (TakesScreenshot) driver;
        File src = ts.getScreenshotAs(OutputType.FILE);

        String path = "test-output/screenshots/" + testName + ".png";
        try {
            Files.createDirectories(Paths.get("test-output/screenshots"));
            Files.copy(src.toPath(), Paths.get(path));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return path;
    }
}