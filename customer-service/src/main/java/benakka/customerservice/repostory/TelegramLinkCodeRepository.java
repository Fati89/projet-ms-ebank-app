package benakka.customerservice.repostory;

import benakka.customerservice.entities.TelegramLinkCode;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;



public interface TelegramLinkCodeRepository extends JpaRepository<TelegramLinkCode, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM TelegramLinkCode c WHERE c.code = :code AND c.used = false")
    Optional<TelegramLinkCode> findAvailableCodeForUpdate(@Param("code") String code
    );

    boolean existsByCode(String code);
}
