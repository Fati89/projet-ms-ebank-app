package benakka.customerservice.services;

import benakka.customerservice.entities.Customer;
import benakka.customerservice.entities.TelegramLinkCode;
import benakka.customerservice.repostory.CustomerRepository;
import benakka.customerservice.repostory.TelegramLinkCodeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class TelegramLinkService {

    private final CustomerRepository customerRepository;
    private final TelegramLinkCodeRepository codeRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public String generateCode(String keycloakId) {

        Customer customer = customerRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        if (customer.getTelegramUserId() != null) {
            throw new RuntimeException("Telegram account already linked");
        }

        String code;

        do {
            code = String.format("%08d", secureRandom.nextInt(100_000_000));
        } while (codeRepository.existsByCode(code));

        TelegramLinkCode linkCode = TelegramLinkCode.builder()
                .code(code)
                .customer(customer)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .used(false)
                .build();

        codeRepository.save(linkCode);

        return code;
    }

    @Transactional
    public void validateCode(String code, Long telegramUserId) {

        if (telegramUserId == null || telegramUserId <= 0) {
            throw new RuntimeException("Invalid Telegram user ID");
        }

        TelegramLinkCode linkCode = codeRepository
                .findAvailableCodeForUpdate(code)
                .orElseThrow(() -> new RuntimeException("Invalid or already used code"));

        if (linkCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Code expired");
        }

        Customer customer = linkCode.getCustomer();

        if (customer.getTelegramUserId() != null) {
            throw new RuntimeException("Customer already linked");
        }

        if (customerRepository.findByTelegramUserId(telegramUserId).isPresent()) {
            throw new RuntimeException("Telegram account already linked to another customer");
        }

        customer.setTelegramUserId(telegramUserId);
        customerRepository.save(customer);

        linkCode.setUsed(true);
        codeRepository.save(linkCode);
    }
}
