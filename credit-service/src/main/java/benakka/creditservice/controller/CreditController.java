package benakka.creditservice.controller;

import benakka.creditservice.dto.CreditRequestDTO;
import benakka.creditservice.dto.CreditDecisionDTO;
import benakka.creditservice.entities.Credit;
import benakka.creditservice.feign.CustomerRestClient;
import benakka.creditservice.service.CreditService;
import benakka.creditservice.feign.FeignConfig;
import benakka.creditservice.dto.CreditDashboardDTO;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/credits")
@RequiredArgsConstructor
public class CreditController {

    private final CreditService creditService;
    private final CustomerRestClient customerRestClient;

    private Long getCustomerIdFromToken(Jwt jwt) {
        String keycloakId = jwt.getSubject();
        var customer = customerRestClient.getCustomerByKeycloakId(keycloakId);
        return customer.getId();
    }

    @PostMapping("/add")
    @PreAuthorize("hasAuthority('CLIENT')")
    public Credit createCredit(@RequestBody CreditRequestDTO dto, @AuthenticationPrincipal Jwt jwt) {
        Long customerId = getCustomerIdFromToken(jwt);
        Credit credit = new Credit();
        credit.setAmount(dto.amount());
        credit.setDuration(dto.duration());
        credit.setCustomerId(customerId);
        return creditService.createCredit(credit);
    }

    @GetMapping("/my-credits")
    @PreAuthorize("hasAuthority('CLIENT')")
    public List<Credit> getMyCredits(@AuthenticationPrincipal Jwt jwt) {
        Long customerId = getCustomerIdFromToken(jwt);
        return creditService.getCreditsByCustomer(customerId);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CONSEILLER')")
    public List<Credit> getAllCredits() {
        return creditService.getAllCredits();
    }

    @GetMapping("/{reference}")
    @PreAuthorize("hasAnyAuthority('CLIENT', 'CONSEILLER')")
    public Credit getCreditByReference(@PathVariable String reference, @AuthenticationPrincipal Jwt jwt, Authentication authentication) {

        Credit credit = creditService.getCreditByReference(reference);
        boolean isConseiller = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("CONSEILLER"::equals);

        if (!isConseiller) {
            Long customerId = getCustomerIdFromToken(jwt);

            if (!credit.getCustomerId().equals(customerId)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Vous ne pouvez pas consulter cette demande"
                );
            }
        }

        return credit;
    }

    @PutMapping("/{reference}/decision")
    @PreAuthorize("hasAuthority('CONSEILLER')")
    public Credit makeDecision(@PathVariable String reference, @RequestBody CreditDecisionDTO dto) {

        return creditService.makeDecision(
                reference,
                dto.status(),
                dto.decisionReason()
        );
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('CONSEILLER')")
    public CreditDashboardDTO getDashboard(
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,

            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return creditService.getDashboard(from, to);
    }
}
