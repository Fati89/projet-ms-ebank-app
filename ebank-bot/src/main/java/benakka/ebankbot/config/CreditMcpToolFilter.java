package benakka.ebankbot.config;

import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.mcp.McpConnectionInfo;
import org.springframework.ai.mcp.McpToolFilter;
import org.springframework.stereotype.Component;

@Component
public class CreditMcpToolFilter implements McpToolFilter {

    @Override
    public boolean test(
            McpConnectionInfo connectionInfo,
            McpSchema.Tool tool
    ) {
        return !tool.name().equals("submit_telegram_credit")
        && !tool.name().equals("get_my_credit_requests");
    }
}