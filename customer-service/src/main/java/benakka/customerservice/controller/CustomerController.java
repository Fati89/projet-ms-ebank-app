package benakka.customerservice.controller;

import benakka.customerservice.entities.Customer;
import benakka.customerservice.repostory.CustomerRepository;
import benakka.customerservice.services.TelegramLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final TelegramLinkService telegramLinkService;

    @GetMapping("/by-keycloak-id/{keycloakId}")
    public Customer getCustomerByKeycloakId(@PathVariable String keycloakId) {
        return customerRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }
    @GetMapping("/telegram/by-user-id/{telegramUserId}")
    @PreAuthorize("hasAuthority('TELEGRAM_LINK')")
    public Map<String, Long> getCustomerIdByTelegramUserId(
            @PathVariable Long telegramUserId) {

        Customer customer = customerRepository
                .findByTelegramUserId(telegramUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No customer is linked to this Telegram account"
                ));

        return Map.of("customerId", customer.getId());
    }

    @PostMapping("/telegram/generate-code")
    @PreAuthorize("hasAuthority('CLIENT')")
    public Map<String, String> generateCode(
            @AuthenticationPrincipal Jwt jwt) {

        String code = telegramLinkService.generateCode(jwt.getSubject());

        return Map.of("code", code);
    }

    @PostMapping("/telegram/validate-code")
    @PreAuthorize("hasAuthority('TELEGRAM_LINK')")
    public Map<String, String> validateCode(
            @RequestParam String code,
            @RequestParam Long telegramUserId) {

        telegramLinkService.validateCode(code, telegramUserId);

        return Map.of("message", "Telegram account linked successfully");
    }


}