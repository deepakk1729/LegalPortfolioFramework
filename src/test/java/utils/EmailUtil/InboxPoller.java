package utils.EmailUtil;

import com.microsoft.graph.models.Message;
import com.microsoft.graph.requests.GraphServiceClient;
import java.time.OffsetDateTime;

import java.util.List;
import java.util.Objects;

public class InboxPoller extends GraphAuth{

    private static final int POLLING_INTERVAL_MS = 10_000; // 10 sec
    private static final int MAX_WAIT_MS = 180_000; // 3 min

    public Message waitForNewEmail(String userEmail, String expectedSender, OffsetDateTime sendTime) {

        GraphServiceClient<?> client = getClient();
        long startTime = System.currentTimeMillis();

        while (System.currentTimeMillis() - startTime < MAX_WAIT_MS) {

            try {
                Message message = Objects.requireNonNull(client
                                .users(userEmail)
                                .mailFolders("Inbox")
                                .messages()
                                .buildRequest()
                                .top(5)
                                .orderBy("receivedDateTime DESC")
                                .get())
                            .getCurrentPage()
                            .get(0);



                // 1. Ignore emails older than sendTime
                if (message.receivedDateTime == null || !message.receivedDateTime.isAfter(sendTime)) {
                    continue;
                }

                // 2. Sender validation
                String actualSender = (message.from != null && message.from.emailAddress != null)
                        ? message.from.emailAddress.address
                        : "";
                if (!expectedSender.equalsIgnoreCase(actualSender)) {
                    continue;
                }

                // 3️. subject validation
//                    if (message.subject == null ||
//                            !message.subject.contains("New Legal Request Allocated")) {
//                        continue;
//                    }

                return message;


            } catch (Exception e) {
                System.out.println("Exception while polling inbox: " + e.getMessage() + " → retrying...");
                try {
                    Thread.sleep(POLLING_INTERVAL_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt(); throw new RuntimeException(ie);
                }
            }
        }

        throw new RuntimeException("Expected email not received within " + (MAX_WAIT_MS / 1000) + " seconds");
    }

    public Message waitForSecondEmail(String userEmail, String expectedSender, OffsetDateTime sendTime, String expectedSubject) {

        GraphServiceClient<?> client = getClient();
        long startTime = System.currentTimeMillis();

        while (System.currentTimeMillis() - startTime < MAX_WAIT_MS) {

            try {
                List<Message> messages = Objects.requireNonNull(client
                                .users(userEmail)
                                .mailFolders("Inbox")
                                .messages()
                                .buildRequest()
                                .top(5)
                                .orderBy("receivedDateTime DESC")
                                .get())
                        .getCurrentPage();

                for(Message message : messages){

                    // 1. Ignore emails older than sendTime
                    if (message.receivedDateTime == null || !message.receivedDateTime.isAfter(sendTime)) {
                        continue;
                    }

                    // 2. Sender validation
                    String actualSender = (message.from != null && message.from.emailAddress != null)
                            ? message.from.emailAddress.address
                            : "";
                    if (!expectedSender.equalsIgnoreCase(actualSender)) {
                        continue;
                    }

                    // 3️. subject validation
                        if (message.subject == null ||
                                !message.subject.contains(expectedSubject)) {
                            continue;
                        }

                    return message;
                }


            } catch (Exception e) {
                System.out.println("Exception while polling inbox: " + e.getMessage() + " → retrying...");
                try {
                    Thread.sleep(POLLING_INTERVAL_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt(); throw new RuntimeException(ie);
                }
            }
        }

        throw new RuntimeException("Expected email not received within " + (MAX_WAIT_MS / 1000) + " seconds");
    }

}
