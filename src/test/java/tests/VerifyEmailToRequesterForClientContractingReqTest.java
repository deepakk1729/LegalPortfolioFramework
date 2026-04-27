package tests;

import base.BaseTest;
import com.microsoft.graph.models.Message;
import io.github.cdimascio.dotenv.Dotenv;
import org.testng.annotations.Test;
import utils.EmailUtil.InboxPoller;
import utils.EmailUtil.ReadInbox;
import utils.EmailUtil.SendMail;

import java.time.OffsetDateTime;

public class VerifyEmailToRequesterForClientContractingReqTest extends BaseTest {

    public static Dotenv dotenv = Dotenv.load();

    private static OffsetDateTime sendTime;
    private static Message newEmail;

    private static final String senderEmail = dotenv.get("ATTORNEY_EMAIL");
    private static final String recipientEmail = dotenv.get("PREPROD_LEGAL_INTAKE_EMAIL");

    @Test
    public void createClientContractingRequest() {

        SendMail mailer = new SendMail();
        sendTime = OffsetDateTime.now();

        String subject = "Test Email Trigger: For Testing Email form";
        String bodyText = "Creating ClientContracting Request For Testing";

        mailer.sendMail(senderEmail, recipientEmail, subject, bodyText);
    }

    @Test(dependsOnMethods = {"createClientContractingRequest"})
    public void verifyRequesterReceivedMailNotification(){

        // Wait and poll for new email
        InboxPoller poller = new InboxPoller();
        newEmail = poller.waitForNewEmail(senderEmail, recipientEmail, sendTime);

        // Read and extract Request ID
        ReadInbox reader = new ReadInbox();
        String requestId = reader.extractRequestIdFromMessage(newEmail);
        System.out.println("Request ID: " + requestId);

        System.out.println("Requester Successfully Received Mail Notification.");
    }

    @Test(dependsOnMethods = {"verifyRequesterReceivedMailNotification"})
    public void verifyEmailSubjectAndBody(){

        ReadInbox reader = new ReadInbox();

        System.out.println("Accessing subject and body....");
        System.out.println();

        // Extract Subject
        String subject = reader.extractSubjectFromMessage(newEmail);
        System.out.println("-----------------Subject------------------");
        System.out.println(subject);

        System.out.println();

        // Extract Body
        String body = reader.extractBodyFromMessage(newEmail);
        System.out.println("------------------Body-----------------");
        System.out.println(body);

    }
}
