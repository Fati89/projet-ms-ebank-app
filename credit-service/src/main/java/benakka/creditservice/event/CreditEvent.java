package benakka.creditservice.event;

import java.math.BigDecimal;
import java.time.Instant;

public record CreditEvent(
        String eventId,
        String eventType,
        String reference,
        Long customerId,
        BigDecimal amount,
        Integer durationMonths,
        String status,
        String reason,
        Instant occurredAt
) {
}
