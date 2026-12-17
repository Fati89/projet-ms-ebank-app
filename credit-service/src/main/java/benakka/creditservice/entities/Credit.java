package benakka.creditservice.entities;

import benakka.creditservice.enums.CreditStatus;
import benakka.creditservice.model.Customer;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Credit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String reference;
    private Long customerId;
    private BigDecimal amount;
    private Integer duration;
    private CreditStatus status;
    private String decisionReason;
    private LocalDateTime createdAt;
    private LocalDateTime decisionAt;
    @Transient
    Customer customer;
}
