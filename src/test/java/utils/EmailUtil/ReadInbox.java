package utils.EmailUtil;

import com.microsoft.graph.models.Message;
import com.microsoft.graph.requests.GraphServiceClient;

import java.util.List;
import java.util.regex.*;
import java.util.Objects;

public class ReadInbox extends GraphAuth {

    public void readMail(String userEmail) {

        try {
            GraphServiceClient<?> client = getClient();

             List<Message> messages = Objects.requireNonNull(client
                             .users(userEmail)
                             .mailFolders("Inbox")
                             .messages()
                             .buildRequest()
                             .top(5)
                             .orderBy("receivedDateTime DESC")
                             .get())
                    .getCurrentPage();

            if (messages.isEmpty()) {
                System.out.println("Inbox is empty!");
            }

            for (Message msg : messages) {
                String from = (msg.from != null && msg.from.emailAddress != null)
                        ? msg.from.emailAddress.address
                        : "unknown";
                String subject = msg.subject != null ? msg.subject : "(No Subject)";
                String received = msg.receivedDateTime != null ? msg.receivedDateTime.toString() : "(No Date)";
                String readStatus = msg.isRead != null && msg.isRead ? "Read" : "Unread";

                System.out.println("Subject : " + subject);
                System.out.println("From    : " + from);
                System.out.println("Received: " + received);
                System.out.println("Status  : " + readStatus);
                System.out.println("-----------------------------------------------------");
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to read inbox", e
            );
        }
    }

    public String extractRequestIdFromMessage(Message msg) {

         // Try extracting from SUBJECT first

        if (msg.subject != null && !msg.subject.trim().isEmpty()) {
            String subject = msg.subject.trim();

            Pattern subjectPattern = Pattern.compile("-\\s*([A-Za-z0-9]+)$");
            Matcher subjectMatcher = subjectPattern.matcher(subject);

            if (subjectMatcher.find()) {
                return subjectMatcher.group(1);
            }
        }

        // Fallback -> extract from BODY

        if (msg.body != null && msg.body.content != null) {

            String body = msg.body.content;

            String textBody = body.replaceAll("<[^>]*>", " ");
            textBody = textBody.replaceAll("&nbsp;", " ");
            textBody = textBody.replaceAll("\\s+", " ").trim();

            Pattern bodyPattern = Pattern.compile("request \\(([^)]+)\\)", Pattern.CASE_INSENSITIVE);
            Matcher bodyMatcher = bodyPattern.matcher(textBody);

            if (bodyMatcher.find()) {
                return bodyMatcher.group(1);
            }
        }

        // 3If not found anywhere
        throw new RuntimeException("Request ID not found.");
    }

    public String extractSubjectFromMessage(Message msg) {
        if (msg.subject == null || msg.subject.trim().isEmpty()) {
            throw new RuntimeException("Email subject is empty");
        }

        return msg.subject.trim();
    }

    public String extractBodyFromMessage(Message msg) {
        if (msg.body == null || msg.body.content == null) {
            throw new RuntimeException("Email body is empty");
        }

        String body = msg.body.content;

        // Remove HTML tags
        String textBody = body.replaceAll("<[^>]*>", " ");
        textBody = textBody.replaceAll("&nbsp;", " ");
        textBody = textBody.replaceAll("\\s+", " ").trim(); // clean extra spaces


        return textBody;
    }

    public String extractRequestType(Message msg) {

        if (msg.body == null || msg.body.content == null) {
            throw new RuntimeException("Email body is empty");
        }

        String body = msg.body.content;

        // Clean HTML
        String textBody = body.replaceAll("<[^>]*>", " ")
                .replaceAll("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();

        // Regex to extract Request Type
        Pattern pattern = Pattern.compile("Request Type:\\s*([A-Za-z]+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(textBody);

        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        throw new RuntimeException("Request Type not found in email body");
    }


}
