package stage.ifm.notificationservice.clients;

import stage.ifm.notificationservice.dto.CustomerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service", configuration = CustomerFeignConfig.class)
public interface CustomerRestClient {

    @GetMapping("/customers/by-keycloak-id/{keycloakId}")
    CustomerResponse getCustomerByKeycloakId(
            @PathVariable("keycloakId") String keycloakId
    );
}
