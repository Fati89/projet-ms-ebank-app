package benakka.creditservice.repository;


import benakka.creditservice.entities.Credit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CreditRepository extends JpaRepository<Credit, Long> {

    List<Credit> findByCustomerId(String customerId);
    Optional<Credit> findByReference(String reference);
    boolean existsByReference(String reference);
}

