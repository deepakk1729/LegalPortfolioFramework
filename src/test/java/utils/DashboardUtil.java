package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.AllocatorPage;

import java.time.Duration;
import java.time.LocalDate;
import org.openqa.selenium.TimeoutException;

public class DashboardUtil{

    public static void pollForRequestAtTop(
            WebDriver driver,
            String subject,
            String type,
            String requester,
            LocalDate sendDate,
            int timeoutSeconds
    ) {

        AllocatorPage allocatorPage = new AllocatorPage(driver);

        long endTime = System.currentTimeMillis() + timeoutSeconds * 1000L;

        // Ensure newest first
        allocatorPage.sortByDateDesc();

        while (System.currentTimeMillis() < endTime) {

            try {
                allocatorPage.refreshPage();

                Thread.sleep(5000); // 5 seconds

                boolean found = allocatorPage.validateTopMostRequest(
                        subject, type, requester, sendDate
                );

                if (found) {
                    System.out.println("Request found and validated.");
                    return;
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception ignored) {
                // Ignore temporary DOM issues
            }
        }

        throw new RuntimeException(
                "Request not found within timeout of " + timeoutSeconds + " seconds."
        );
    }
}
