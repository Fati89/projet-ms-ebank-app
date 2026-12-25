package stage.ifm.notificationservice.dto;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String keycloakId,
        Long telegramUserId
) {
}
