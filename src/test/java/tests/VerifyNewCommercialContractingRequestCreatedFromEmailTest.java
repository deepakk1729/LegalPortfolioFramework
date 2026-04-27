package tests;


import base.BaseTest;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AllocatorPage;
import pages.LoginPage;
import utils.BasicUtil;
import utils.DashboardUtil;
import utils.EmailUtil.SendMail;

import java.time.LocalDate;

public class VerifyNewCommercialContractingRequestCreatedFromEmailTest extends BaseTest {

    public static Dotenv dotenv = Dotenv.load();

    private static final String senderEmail = dotenv.get("ATTORNEY_EMAIL");
    private static final String recipientEmail = dotenv.get("PREPROD_LEGAL_INTAKE_EMAIL");
    private static final String subject = "Test Email Trigger: For Testing Email form";
    private static final String Type = "CommercialContracting";
    private static LocalDate sendDate;

    @Test
    public void createCommercialContractingRequest() {
        SendMail mailer = new SendMail();
        sendDate = LocalDate.now();

        String bodyText = "Creating CommercialContracting Request For Testing";

        mailer.sendMail(senderEmail, recipientEmail, subject, bodyText);
    }

    @Test(dependsOnMethods = "createCommercialContractingRequest")
//    @Test
    public void searchRequestInDashboard() {

        // Login as Allocator
        String username = dotenv.get("ALLOCATOR_EMAIL");
        String password = dotenv.get("ALLOCATOR_PASSWORD");

        try {
            // Navigate to the platform
            driver.manage().deleteAllCookies();
            driver.get(dotenv.get("PREPROD_LEGAL_INTAKE_PORTAL_URL"));

            // Login as Allocator
            LoginPage login = new LoginPage(driver);
            login.login(username, password);

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Login failed: " + e.getMessage());
        }

        AllocatorPage allocatorPage = new AllocatorPage(driver);

        Assert.assertNotNull(senderEmail);
        String name = BasicUtil.extractNameFromEmail(senderEmail);

        try {
            //// first search in Closed Tab

            allocatorPage.openClosedTab();
            // validate top most request
            DashboardUtil.pollForRequestAtTop(driver, subject, Type, name, sendDate, 60);


        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Searching request In Dashboard failed: " + e.getMessage());
        }

    }
}
