package benakka.customerservice;

import benakka.customerservice.entities.Customer;
import benakka.customerservice.repostory.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }
    @Bean
    CommandLineRunner start(CustomerRepository customerRepository) {
        return args -> {

            customerRepository.save(Customer.builder()
                    .name("Client")
                    .email("imane@gmail.com")
                    .keycloakId("ef1b7336-1801-4798-bdc0-cfa46046028a")
                    .build());

            customerRepository.save(Customer.builder()
                    .name("Conseiller")
                    .email("fati@gmail.com")
                    .keycloakId("00a91021-94e3-4842-b967-2fd0d3090b59")
                    .build());
        };
    }
}
