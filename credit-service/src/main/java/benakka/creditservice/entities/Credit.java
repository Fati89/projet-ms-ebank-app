package benakka.creditservice.entities;

import benakka.creditservice.enums.CreditStatus;
import benakka.creditservice.model.Customer;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity @Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Credit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String reference;
    private String customerId;
    private BigDecimal amount;
    private Integer duration;
    private CreditStatus status;
    private String decisionReason;
    @Transient
    Customer customer;
}
