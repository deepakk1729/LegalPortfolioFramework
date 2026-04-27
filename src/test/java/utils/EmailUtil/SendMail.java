package utils.EmailUtil;

import com.microsoft.graph.models.*;
import com.microsoft.graph.requests.AttachmentCollectionPage;
import com.microsoft.graph.requests.AttachmentCollectionResponse;
import com.microsoft.graph.requests.GraphServiceClient;
import utils.BasicUtil;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

public class SendMail extends GraphAuth {

    public void sendMail(String senderEmail,
                         String recipientEmail,
                         String subject,
                         String bodyText) {

        try {
            GraphServiceClient<?> client = getClient();

            Message message = new Message();
            message.subject = subject;

            ItemBody body = new ItemBody();
            body.contentType = BodyType.TEXT;
            body.content = bodyText;
            message.body = body;

            Recipient toRecipient = new Recipient();
            EmailAddress emailAddress = new EmailAddress();
            emailAddress.address = recipientEmail;
            toRecipient.emailAddress = emailAddress;

            message.toRecipients = List.of(toRecipient);

            client.users(senderEmail)
                    .sendMail(
                            UserSendMailParameterSet
                                    .newBuilder()
                                    .withMessage(message)
                                    .withSaveToSentItems(true)
                                    .build()
                    )
                    .buildRequest()
                    .post();

            System.out.println("Email sent successfully from " + senderEmail +
                    " to " + recipientEmail);
        } catch (Exception e) {
            System.err.println("Failed to send email from " + senderEmail +
                    " to " + recipientEmail);
            e.printStackTrace();
        }
    }

    public void sendMailWithAttachment(String senderEmail,
                                       String recipientEmail,
                                       String subject,
                                       String bodyText,
                                       String filePath) {

        try {
            GraphServiceClient<?> client = getClient();

            Message message = new Message();
            message.subject = subject;

            ItemBody body = new ItemBody();
            body.contentType = BodyType.TEXT;
            body.content = bodyText;
            message.body = body;

            Recipient toRecipient = new Recipient();
            EmailAddress emailAddress = new EmailAddress();
            emailAddress.address = recipientEmail;
            toRecipient.emailAddress = emailAddress;

            message.toRecipients = List.of(toRecipient);

            FileAttachment attachment = new FileAttachment();
            Path path = Paths.get(filePath);

            attachment.name = path.getFileName().toString();
            attachment.contentBytes = Files.readAllBytes(path);
            attachment.oDataType = "#microsoft.graph.fileAttachment";

            message.attachments = BasicUtil.buildAttachment(attachment);

            client.users(senderEmail)
                    .sendMail(
                            UserSendMailParameterSet
                                    .newBuilder()
                                    .withMessage(message)
                                    .withSaveToSentItems(true)
                                    .build()
                    )
                    .buildRequest()
                    .post();

            System.out.println("Email with attachment sent successfully from " + senderEmail +
                    " to " + recipientEmail);
        } catch (Exception e) {
            System.err.println("Failed to send email with attachment from " + senderEmail +
                    " to " + recipientEmail);
            e.printStackTrace();
        }
    }
}
