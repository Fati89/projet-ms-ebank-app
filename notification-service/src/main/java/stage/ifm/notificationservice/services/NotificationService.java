package stage.ifm.notificationservice.services;



import stage.ifm.notificationservice.dto.NotificationResponse;
import stage.ifm.notificationservice.entities.Notification;
import stage.ifm.notificationservice.events.CreditEvent;
import stage.ifm.notificationservice.repositories.NotificationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;


    public void processCreditDecision(CreditEvent event) {

        if (event.eventId() == null || event.eventId().isBlank()) {
            throw new IllegalArgumentException("eventId obligatoire");
        }

        if (repository.existsByEventId(event.eventId())) {
            return;
        }

        if (!"CREDIT_DECIDED".equals(event.eventType())) {
            return;
        }

        if (event.customerId() == null || event.reference() == null) {
            throw new IllegalArgumentException(
                    "Informations client ou référence manquantes"
            );
        }

        Notification notification = new Notification();

        notification.setEventId(event.eventId());
        notification.setCustomerId(event.customerId());
        notification.setReference(event.reference());
        notification.setType(event.status());

        if ("ACCEPTED".equals(event.status())) {
            notification.setTitle("Crédit accepté");
            notification.setMessage(
                    "Bonne nouvelle ! Votre demande de crédit "
                            + event.reference()
                            + " a été acceptée."
            );

        } else if ("REJECTED".equals(event.status())) {
            notification.setTitle("Crédit refusé");

            String reason = event.reason() == null
                    || event.reason().isBlank()
                    ? "Aucun motif communiqué."
                    : event.reason();

            notification.setMessage(
                    "Votre demande de crédit "
                            + event.reference()
                            + " a été refusée. Motif : "
                            + reason
            );

        } else {
            return;
        }

        notification.setRead(false);
        notification.setCreatedAt(
                event.occurredAt() != null
                        ? event.occurredAt()
                        : Instant.now()
        );

        repository.saveAndFlush(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(
            Long customerId
    ) {
        return repository
                .findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long customerId) {
        return repository.countByCustomerIdAndReadFalse(customerId);
    }

    @Transactional
    public NotificationResponse markAsRead(
            Long id,
            Long customerId
    ) {
        Notification notification = repository
                .findByIdAndCustomerId(id, customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Notification introuvable"
                        )
                );

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(Instant.now());
        }

        return NotificationResponse.from(
                repository.save(notification)
        );
    }

    @Transactional
    public int markAllAsRead(Long customerId) {

        List<Notification> notifications =
                repository
                        .findByCustomerIdAndReadFalseOrderByCreatedAtDesc(
                                customerId
                        );

        Instant now = Instant.now();

        for (Notification notification : notifications) {
            notification.setRead(true);
            notification.setReadAt(now);
        }

        repository.saveAll(notifications);

        return notifications.size();
    }
}
