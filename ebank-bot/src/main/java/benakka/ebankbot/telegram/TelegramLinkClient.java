package benakka.ebankbot.telegram;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class TelegramLinkClient {

    private final RestClient restClient;
    private final OAuth2AuthorizedClientManager authorizedClientManager;

    public TelegramLinkClient(
            RestClient.Builder restClientBuilder,
            OAuth2AuthorizedClientManager authorizedClientManager,
            @Value("${customer-service.base-url:http://localhost:8081}")
            String customerServiceUrl
    ) {
        this.restClient = restClientBuilder.baseUrl(customerServiceUrl).build();
        this.authorizedClientManager = authorizedClientManager;
    }

    public void link(String code, Long telegramUserId) {
        String token = getAccessToken();

        restClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/customers/telegram/validate-code")
                        .queryParam("code", code)
                        .queryParam("telegramUserId", telegramUserId)
                        .build())
                .headers(headers -> headers.setBearerAuth(token))
                .retrieve()
                .toBodilessEntity();
    }

    public boolean isLinked(Long telegramUserId) {
        String token = getAccessToken();

        try {
            Map<String, Long> response = restClient.get()
                    .uri(
                            "/customers/telegram/by-user-id/{telegramUserId}",
                            telegramUserId
                    )
                    .headers(headers -> headers.setBearerAuth(token))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            return response != null && response.get("customerId") != null;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        }
    }

    private String getAccessToken() {
        var request = OAuth2AuthorizeRequest
                .withClientRegistrationId("ebank-mcp-client-credentials")
                .principal("telegram-bot")
                .build();

        var authorizedClient = authorizedClientManager.authorize(request);
        if (authorizedClient == null) {
            throw new IllegalStateException(
                    "Could not obtain the Telegram service access token"
            );
        }

        return authorizedClient.getAccessToken().getTokenValue();
    }
}