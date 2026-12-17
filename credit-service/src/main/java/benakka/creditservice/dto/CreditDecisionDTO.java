package benakka.creditservice.dto;

import benakka.creditservice.enums.CreditStatus;

public record CreditDecisionDTO(
        CreditStatus status,
        String decisionReason
) {}