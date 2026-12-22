package benakka.ebankbot.telegram;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class CreditMcpInvoker {

    private final List<McpSyncClient> clients;

    public CreditMcpInvoker(List<McpSyncClient> clients) {
        this.clients = clients;
    }

    public String submit(
            Long telegramUserId,
            BigDecimal amount,
            Integer duration
    ) {
        McpSyncClient creditClient = clients.stream()
                .filter(client -> client.getServerInfo() != null)
                .filter(client -> "credit-service".equals(
                        client.getServerInfo().name()
                ))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("Credit MCP server not found")
                );

        McpSchema.CallToolResult result = creditClient.callTool(
                new McpSchema.CallToolRequest(
                        "submit_telegram_credit",
                        Map.of(
                                "telegramUserId", telegramUserId,
                                "amount", amount,
                                "duration", duration
                        )
                )
        );

        if (Boolean.TRUE.equals(result.isError())) {
            throw new IllegalStateException(
                    "The credit MCP tool returned an error: " + result.content()
            );
        }

        return result.content().stream()
                .filter(McpSchema.TextContent.class::isInstance)
                .map(McpSchema.TextContent.class::cast)
                .map(McpSchema.TextContent::text)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("The MCP tool returned no reference")
                );
    }

    public String getMyCreditRequests(Long telegramUserId) {
    McpSyncClient creditClient = clients.stream()
            .filter(client -> client.getServerInfo() != null)
            .filter(client -> "credit-service".equals(
                    client.getServerInfo().name()
            ))
            .findFirst()
            .orElseThrow(() ->
                    new IllegalStateException("Credit MCP server not found")
            );

    McpSchema.CallToolResult result = creditClient.callTool(
            new McpSchema.CallToolRequest(
                    "get_my_credit_requests",
                    Map.of("telegramUserId", telegramUserId)
            )
    );

    if (Boolean.TRUE.equals(result.isError())) {
        throw new IllegalStateException(
                "The credit MCP tool returned an error: " + result.content()
        );
    }

    return result.content().stream()
            .filter(McpSchema.TextContent.class::isInstance)
            .map(McpSchema.TextContent.class::cast)
            .map(McpSchema.TextContent::text)
            .findFirst()
            .orElseThrow(() ->
                    new IllegalStateException("The MCP tool returned no result")
            );
}
}