package benakka.creditservice.mcp;

import benakka.creditservice.entities.Credit;
import benakka.creditservice.feign.CustomerRestClient;
import benakka.creditservice.service.CreditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import java.util.List;
import java.util.stream.Collectors;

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

    @McpTool(
        name = "get_my_credit_requests",
        description = "Consulte les demandes de crédit du client lié à cet identifiant Telegram."
)
@PreAuthorize("hasAuthority('TELEGRAM_LINK')")
public String getMyCreditRequests(
        @McpToolParam(description = "Identifiant Telegram de l'expéditeur fourni par le bot")
        Long telegramUserId
) {
    Map<String, Long> linkedCustomer =
            customerRestClient.getCustomerIdByTelegramUserId(telegramUserId);

    Long customerId = linkedCustomer.get("customerId");
    List<Credit> credits = creditService.getCreditsByCustomer(customerId);

    if (credits.isEmpty()) {
        return "Aucune demande de crédit n'a été trouvée pour ton compte.";
    }

    return credits.stream()
            .map(this::formatCredit)
            .collect(Collectors.joining("\n\n"));
}

private String formatCredit(Credit credit) {
    String result = "Référence : " + credit.getReference()
            + "\nStatut : " + credit.getStatus()
            + "\nMontant : " + credit.getAmount() + " MAD"
            + "\nDurée : " + credit.getDuration() + " mois"
            + "\nDéposée le : " + credit.getCreatedAt();

    if (credit.getDecisionReason() != null
            && !credit.getDecisionReason().isBlank()) {
        result += "\nMotif : " + credit.getDecisionReason();
    }

    return result;
}
}