package utils.EmailUtil;

import com.azure.identity.ClientSecretCredential;
import com.azure.identity.ClientSecretCredentialBuilder;
import com.microsoft.graph.authentication.TokenCredentialAuthProvider;
import com.microsoft.graph.requests.GraphServiceClient;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.List;

public abstract class GraphAuth {

    protected GraphServiceClient<?> getClient() {

        try {
            Dotenv dotenv = Dotenv.load();

            String clientId = dotenv.get("CLIENT_ID");
            String tenantId = dotenv.get("TENANT_ID");
            String clientSecret = dotenv.get("CLIENT_SECRET");

            if (clientId == null || tenantId == null || clientSecret == null) {
                throw new IllegalStateException(
                        "Missing CLIENT_ID / TENANT_ID / CLIENT_SECRET in .env file"
                );
            }

            ClientSecretCredential credential =
                    new ClientSecretCredentialBuilder()
                            .clientId(clientId)
                            .tenantId(tenantId)
                            .clientSecret(clientSecret)
                            .build();

            TokenCredentialAuthProvider authProvider =
                    new TokenCredentialAuthProvider(
                            List.of("https://graph.microsoft.com/.default"),
                            credential
                    );

            return GraphServiceClient.builder()
                    .authenticationProvider(authProvider)
                    .buildClient();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to initialize Microsoft Graph client", e
            );
        }
    }
}
