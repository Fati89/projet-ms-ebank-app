package benakka.creditservice.repository;


import benakka.creditservice.entities.Credit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CreditRepository extends JpaRepository<Credit, Long> {

    List<Credit> findByCustomerId(Long customerId);
    Optional<Credit> findByReference(String reference);
    boolean existsByReference(String reference);
    List<Credit> findByCreatedAtGreaterThanEqual(LocalDateTime from);
    List<Credit> findByCreatedAtBefore(LocalDateTime toExclusive);
    List<Credit> findByCreatedAtGreaterThanEqualAndCreatedAtBefore(
            LocalDateTime from,
            LocalDateTime toExclusive
    );
}

