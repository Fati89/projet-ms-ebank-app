package benakka.creditservice.feign;

import benakka.creditservice.model.Customer;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

@FeignClient(name = "customer-service", configuration = FeignConfig.class)
public interface CustomerRestClient {

    @GetMapping("/customers/{id}")
    Customer getCustomerById(@PathVariable Long id);

    @GetMapping("/customers/by-keycloak-id/{keycloakId}")
    Customer getCustomerByKeycloakId(
            @PathVariable String keycloakId
    );

    @GetMapping("/customers/telegram/by-user-id/{telegramUserId}")
    Map<String, Long> getCustomerIdByTelegramUserId(
            @PathVariable("telegramUserId") Long telegramUserId
    );
}