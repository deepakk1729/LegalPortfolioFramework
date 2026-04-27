package tests;

import base.BaseTest;
import com.microsoft.graph.models.Message;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.EmailUtil.InboxPoller;
import utils.EmailUtil.ReadInbox;
import utils.EmailUtil.SendMail;

import java.time.OffsetDateTime;

public class VerifyReqTypeForReqCreatedViaEmailTest {

    public static Dotenv dotenv = Dotenv.load();

    private static OffsetDateTime sendTime;

    private static final String expectedRequestType = "NRL";

    private static final String senderEmail = dotenv.get("ATTORNEY_EMAIL");
    private static final String recipientEmail = dotenv.get("PREPROD_LEGAL_INTAKE_EMAIL");

    @Test
    public void createNRLRequest() {

        SendMail mailer = new SendMail();
        sendTime = OffsetDateTime.now();

        String subject = "Test Email Trigger: For Testing Email form";
        String bodyText = "Creating " + expectedRequestType + " Request For Testing";

        mailer.sendMail(senderEmail, recipientEmail, subject, bodyText);
    }

    @Test(dependsOnMethods = {"createNRLRequest"})
    public void verifyRequestType() {

        InboxPoller poller = new InboxPoller();
        ReadInbox reader = new ReadInbox();

        Message newEmail = poller.waitForSecondEmail(senderEmail, recipientEmail, sendTime, "New Legal Request Allocated");

        String actualRequestType = reader.extractRequestType(newEmail);

        System.out.println(actualRequestType);

        Assert.assertEquals(
                actualRequestType,
                expectedRequestType,
                "Request Type mismatch!"
        );

        System.out.println("Request Type - " + expectedRequestType + " verified successfully");
    }
}
