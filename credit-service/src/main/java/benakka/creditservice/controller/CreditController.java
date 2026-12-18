package benakka.creditservice.controller;

import benakka.creditservice.dto.CreditRequestDTO;
import benakka.creditservice.dto.CreditDecisionDTO;
import benakka.creditservice.entities.Credit;
import benakka.creditservice.service.CreditService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/credits")
@RequiredArgsConstructor
public class CreditController {

    private final CreditService creditService;

    @PostMapping("/add")
    @PreAuthorize("hasAnyAuthority('CLIENT')")
    public Credit createCredit(@RequestBody CreditRequestDTO dto, Long customerId) {

        customerId = new Long(1);
        Credit credit = new Credit();
        credit.setAmount(dto.amount());
        credit.setDuration(dto.duration());
        credit.setCustomerId(customerId);

        return creditService.createCredit(credit);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyAuthority('CLIENT')")
    public List<Credit> getCreditsByCustomer(@PathVariable String customerId) {
        return creditService.getCreditsByCustomer(customerId);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('CONSEILLER')")
    public List<Credit> getAllCredits() {
        return creditService.getAllCredits();
    }

    @GetMapping("/{reference}")
    @PreAuthorize("hasAnyAuthority('CLIENT', 'CONSEILLER')")
    public Credit getCreditByReference(@PathVariable String reference) {
        return creditService.getCreditByReference(reference);
    }

    @PutMapping("/{reference}/decision")
    @PreAuthorize("hasAnyAuthority('CONSEILLER')")
    public Credit makeDecision(@PathVariable String reference, @RequestBody CreditDecisionDTO dto) {
        return creditService.makeDecision(reference, dto.status(), dto.decisionReason());
    }

    @GetMapping("/auth")
    public Authentication authentication(Authentication authentication){
        return authentication;
    }


}