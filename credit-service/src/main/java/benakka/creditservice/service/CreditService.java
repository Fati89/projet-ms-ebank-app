package benakka.creditservice.service;

import benakka.creditservice.entities.Credit;
import benakka.creditservice.enums.CreditStatus;
import benakka.creditservice.event.CreditEventPublisher;
import benakka.creditservice.repository.CreditRepository;
import benakka.creditservice.dto.CreditDashboardDTO;
import java.time.Duration;
import java.time.LocalDate;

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
    private final CreditEventPublisher eventPublisher;

    public Credit createCredit(Credit credit) {
        credit.setReference("CR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        credit.setStatus(CreditStatus.PENDING);
        credit.setCreatedAt(LocalDateTime.now());
        eventPublisher.publishCreated(creditRepository.save(credit));
        return creditRepository.save(credit);
    }

    public List<Credit> getCreditsByCustomer(Long customerId) {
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
        credit.setDecisionAt(LocalDateTime.now());
        eventPublisher.publishDecision(creditRepository.save(credit));
        return creditRepository.save(credit);
    }

    public CreditDashboardDTO getDashboard(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date de début doit précéder la date de fin."
            );
        }

        LocalDateTime start = from == null ? null : from.atStartOfDay();
        LocalDateTime endExclusive =
                to == null ? null : to.plusDays(1).atStartOfDay();

        List<Credit> credits;

        if (start == null && endExclusive == null) {
            credits = creditRepository.findAll();
        } else if (start == null) {
            credits = creditRepository.findByCreatedAtBefore(endExclusive);
        } else if (endExclusive == null) {
            credits = creditRepository.findByCreatedAtGreaterThanEqual(start);
        } else {
            credits = creditRepository
                    .findByCreatedAtGreaterThanEqualAndCreatedAtBefore(
                            start,
                            endExclusive
                    );
        }

        long pending = credits.stream()
                .filter(credit -> credit.getStatus() == CreditStatus.PENDING)
                .count();

        long accepted = credits.stream()
                .filter(credit -> credit.getStatus() == CreditStatus.ACCEPTED)
                .count();

        long rejected = credits.stream()
                .filter(credit -> credit.getStatus() == CreditStatus.REJECTED)
                .count();

        List<Credit> decided = credits.stream()
                .filter(credit ->
                        credit.getStatus() == CreditStatus.ACCEPTED
                                || credit.getStatus() == CreditStatus.REJECTED)
                .filter(credit ->
                        credit.getCreatedAt() != null
                                && credit.getDecisionAt() != null)
                .toList();

        Double averageHours = decided.isEmpty()
                ? null
                : decided.stream()
                .mapToLong(credit -> Duration.between(
                        credit.getCreatedAt(),
                        credit.getDecisionAt()
                ).toSeconds())
                .average()
                .orElse(0.0) / 3600.0;

        return new CreditDashboardDTO(
                pending,
                accepted,
                rejected,
                averageHours
        );
    }
}

