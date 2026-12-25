package stage.ifm.notificationservice.repositories;


import stage.ifm.notificationservice.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByEventId(String eventId);

    List<Notification> findByCustomerIdOrderByCreatedAtDesc(
            Long customerId
    );

    List<Notification> findByCustomerIdAndReadFalseOrderByCreatedAtDesc(
            Long customerId
    );

    Optional<Notification> findByIdAndCustomerId(
            Long id,
            Long customerId
    );

    long countByCustomerIdAndReadFalse(Long customerId);
}
