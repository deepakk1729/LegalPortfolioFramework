package utils;

import com.microsoft.graph.models.FileAttachment;
import com.microsoft.graph.requests.AttachmentCollectionPage;
import com.microsoft.graph.requests.AttachmentCollectionResponse;

public class BasicUtil {

    public static String extractNameFromEmail(String email) {

        String[] parts = email.split("@")[0]
                .replaceAll("\\d+", "")   // remove digits
                .toLowerCase()
                .split("\\.");

        if (parts.length >= 2) {
            return parts[1] + " " + parts[0];   // firstname lastname
        }

        return parts[0];
    }

    public static AttachmentCollectionPage buildAttachment(FileAttachment attachment) {

        AttachmentCollectionPage page =
                new AttachmentCollectionPage(
                        new AttachmentCollectionResponse(),
                        null
                );

        page.getCurrentPage().add(attachment);
        return page;
    }
}
