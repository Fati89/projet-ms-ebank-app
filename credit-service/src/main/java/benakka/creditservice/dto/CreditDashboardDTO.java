package benakka.creditservice.dto;

public record CreditDashboardDTO(
        long pendingCount,
        long acceptedCount,
        long rejectedCount,
        Double averageDecisionDelayHours
) {
}