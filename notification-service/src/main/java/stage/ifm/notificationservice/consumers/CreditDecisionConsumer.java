package stage.ifm.notificationservice.consumers;

import com.fasterxml.jackson.databind.ObjectMapper;

import stage.ifm.notificationservice.events.CreditEvent;
import stage.ifm.notificationservice.services.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreditDecisionConsumer {

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    @KafkaListener(
            topics = "credit-decided",
            groupId = "notification-service-group"
    )
    public void consume(String message) {

        try {
            CreditEvent event =
                    objectMapper.readValue(message, CreditEvent.class);

            log.info(
                    "Événement Kafka reçu : {}",
                    event.eventId()
            );

            notificationService.processCreditDecision(event);

            log.info(
                    "Événement traité : {}",
                    event.eventId()
            );

        } catch (Exception exception) {

            log.error(
                    "Erreur lors du traitement de l'événement Kafka : {}",
                    message,
                    exception
            );


            throw new IllegalStateException(
                    "Échec du traitement de l'événement Kafka",
                    exception
            );
        }
    }
}
