package utils.EmailUtil;

import com.microsoft.graph.models.Message;
import com.microsoft.graph.models.MessageReplyParameterSet;
import com.microsoft.graph.requests.GraphServiceClient;

public class WriteMail extends GraphAuth{

    public void replyToMail(String userEmail, Message originalMessage, String replyText) {

        try {
            GraphServiceClient<?> client = getClient();

            if (originalMessage == null || originalMessage.id == null) {
                throw new RuntimeException("Original message or message ID is null");
            }

            client.users(userEmail)
                    .messages(originalMessage.id)
                    .reply(
                            MessageReplyParameterSet
                                    .newBuilder()
                                    .withComment(replyText)
                                    .build()
                    )
                    .buildRequest()
                    .post();

            System.out.println("Reply sent successfully.");

        } catch (Exception e) {
            throw new RuntimeException("Failed to reply to email", e);
        }
    }
}
