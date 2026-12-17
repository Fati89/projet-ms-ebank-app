package benakka.creditservice.dto;

import java.math.BigDecimal;

public record CreditRequestDTO(
        BigDecimal amount,
        Integer duration,
        Long customerId
) {}
