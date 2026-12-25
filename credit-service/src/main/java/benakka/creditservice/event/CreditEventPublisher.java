package benakka.creditservice.event;


import benakka.creditservice.entities.Credit;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreditEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishCreated(Credit credit) {
        CreditEvent event = buildEvent(credit, "CREDIT_CREATED");

        publish("credit-created", event);
    }

    public void publishDecision(Credit credit) {
        CreditEvent event = buildEvent(credit, "CREDIT_DECIDED");

        publish("credit-decided", event);
    }

    private CreditEvent buildEvent(
            Credit credit,
            String eventType
    ) {
        return new CreditEvent(
                UUID.randomUUID().toString(),
                eventType,
                credit.getReference(),
                credit.getCustomerId(),
                credit.getAmount(),
                credit.getDuration(),
                credit.getStatus().name(),
                credit.getDecisionReason(),
                Instant.now()
        );
    }

    private void publish(String topic, CreditEvent event) {

        try {
            String json = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    topic,
                    event.reference(),
                    json
            ).whenComplete((result, exception) -> {

                if (exception != null) {
                    log.error(
                            "Échec publication Kafka : {}",
                            event.eventId(),
                            exception
                    );
                } else {
                    log.info(
                            "Événement publié : {} dans {}",
                            event.eventId(),
                            topic
                    );
                }
            });

        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Impossible de convertir l'événement en JSON",
                    exception
            );
        }
    }
}
