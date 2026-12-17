package benakka.customerservice.controller;

import benakka.customerservice.entities.Customer;
import benakka.customerservice.repostory.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerRepository customerRepository;

    @GetMapping("/by-keycloak-id/{keycloakId}")
    public Customer getCustomerByKeycloakId(
            @PathVariable String keycloakId) {

        return customerRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));
    }

}