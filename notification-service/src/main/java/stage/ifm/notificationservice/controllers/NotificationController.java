package stage.ifm.notificationservice.controllers;


import stage.ifm.notificationservice.clients.CustomerRestClient;
import stage.ifm.notificationservice.dto.NotificationResponse;
import stage.ifm.notificationservice.services.NotificationService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class NotificationController {

    private final NotificationService notificationService;
    private final CustomerRestClient customerRestClient;

    private Long getCustomerId(Jwt jwt) {
        var customer = customerRestClient.getCustomerByKeycloakId(jwt.getSubject());
        if (customer.id() == null) {
            throw new IllegalStateException(
                    "Le service client n'a pas retourné d'identifiant client"
            );
        }
        return customer.id();
    }

    @GetMapping("/myNotification")
    public ResponseEntity<List<NotificationResponse>> getMyNotifications(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                notificationService.getMyNotifications(getCustomerId(jwt))
        );
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(
                Map.of(
                        "unreadCount",
                        notificationService.getUnreadCount(getCustomerId(jwt))
                )
        );
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                notificationService.markAsRead(id, getCustomerId(jwt))
        );
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Map<String, Integer>> markAllAsRead(@AuthenticationPrincipal Jwt jwt) {
        int count = notificationService.markAllAsRead(getCustomerId(jwt));

        return ResponseEntity.ok(
                Map.of("updatedCount", count)
        );
    }
}
