package stage.ifm.notificationservice.dto;

import stage.ifm.notificationservice.entities.Notification;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        String eventId,
        String reference,
        String title,
        String message,
        String type,
        boolean read,
        Instant createdAt,
        Instant readAt
) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getEventId(),
                notification.getReference(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.isRead(),
                notification.getCreatedAt(),
                notification.getReadAt()
        );
    }
}
