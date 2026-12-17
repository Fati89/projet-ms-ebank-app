package benakka.creditservice.service;

import benakka.creditservice.entities.Credit;
import benakka.creditservice.enums.CreditStatus;
import benakka.creditservice.repository.CreditRepository;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreditService {

    private final CreditRepository creditRepository;

    public Credit createCredit(Credit credit) {
        credit.setReference("CR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        credit.setStatus(CreditStatus.PENDING);
        credit.setCreatedAt(LocalDateTime.now());
        credit.setDecisionAt(LocalDateTime.now());
        return creditRepository.save(credit);
    }

    public List<Credit> getCreditsByCustomer(String customerId) {
        return creditRepository.findByCustomerId(customerId);
    }

    public List<Credit> getAllCredits() {
        return creditRepository.findAll();
    }

    public Credit getCreditByReference(String reference) {
        return creditRepository.findByReference(reference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Credit request not found"
                ));
    }

    public Credit makeDecision(String reference, CreditStatus decision, String reason) {

        Credit credit = getCreditByReference(reference);
        if (credit.getStatus() != CreditStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This credit request has already been processed");
        }

        if (decision != CreditStatus.ACCEPTED && decision != CreditStatus.REJECTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Decision must be ACCEPTED or REJECTED");
        }

        credit.setStatus(decision);
        credit.setDecisionReason(reason);

        return creditRepository.save(credit);
    }
}

