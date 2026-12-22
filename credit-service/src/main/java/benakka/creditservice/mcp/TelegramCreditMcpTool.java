package benakka.creditservice.mcp;

import benakka.creditservice.entities.Credit;
import benakka.creditservice.feign.CustomerRestClient;
import benakka.creditservice.service.CreditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;

import java.math.BigDecimal;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class TelegramCreditMcpTool {

    private final CustomerRestClient customerRestClient;
    private final CreditService creditService;

    @McpTool(
            name = "submit_telegram_credit",
            description = "Enregistre une demande de crédit pour un client Telegram déjà lié."
    )
    @PreAuthorize("hasAuthority('TELEGRAM_LINK')")
    public String submitTelegramCredit(
            @McpToolParam(description = "Identifiant Telegram vérifié par le bot")
            Long telegramUserId,
            @McpToolParam(description = "Montant demandé")
            BigDecimal amount,
            @McpToolParam(description = "Durée du crédit en mois")
            Integer duration
    ) {
        Map<String, Long> linkedCustomer =
                customerRestClient.getCustomerIdByTelegramUserId(telegramUserId);

        Credit credit = new Credit();
        credit.setCustomerId(linkedCustomer.get("customerId"));
        credit.setAmount(amount);
        credit.setDuration(duration);

        Credit created = creditService.createCredit(credit);
        return created.getReference();
    }
}