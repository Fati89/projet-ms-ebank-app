package benakka.creditservice.controller;

import benakka.creditservice.dto.CreditRequestDTO;
import benakka.creditservice.dto.CreditDecisionDTO;
import benakka.creditservice.entities.Credit;
import benakka.creditservice.service.CreditService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/credits")
@RequiredArgsConstructor
public class CreditController {

    private final CreditService creditService;

    @PostMapping
    public Credit createCredit(@RequestBody CreditRequestDTO dto) {

        Credit credit = new Credit();
        credit.setAmount(dto.amount());
        credit.setDuration(dto.duration());

        String customerId = "C1";

        return creditService.createCredit(credit, customerId);
    }

    @GetMapping("/customer/{customerId}")
    public List<Credit> getCreditsByCustomer(@PathVariable String customerId) {
        return creditService.getCreditsByCustomer(customerId);
    }

    @GetMapping
    public List<Credit> getAllCredits() {
        return creditService.getAllCredits();
    }

    @GetMapping("/{reference}")
    public Credit getCreditByReference(@PathVariable String reference) {
        return creditService.getCreditByReference(reference);
    }

    @PutMapping("/{reference}/decision")
    public Credit makeDecision(@PathVariable String reference, @RequestBody CreditDecisionDTO dto) {
        return creditService.makeDecision(reference, dto.status(), dto.decisionReason());
    }
}