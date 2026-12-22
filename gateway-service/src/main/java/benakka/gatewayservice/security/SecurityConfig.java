
package benakka.gatewayservice.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http,
            JwtAuthConverter jwtAuthConverter) {

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                .authorizeExchange(exchange -> exchange

                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Création d'une demande de crédit
                        .pathMatchers(HttpMethod.POST,
                                "/CREDIT-SERVICE/credits/add")
                        .hasAuthority("CLIENT")

                        // Consultation des crédits d'un client
                        .pathMatchers(HttpMethod.GET,
                                "/CREDIT-SERVICE/credits/customer/**")
                        .hasAuthority("CLIENT")

                        // Consultation de toutes les demandes
                        .pathMatchers(HttpMethod.GET,
                                "/CREDIT-SERVICE/credits")
                        .hasAuthority("CONSEILLER")

                        // Prise de décision par le conseiller
                        .pathMatchers(HttpMethod.PUT,
                                "/CREDIT-SERVICE/credits/*/decision")
                        .hasAuthority("CONSEILLER")

                        // Test de l'authentification
                        .pathMatchers(HttpMethod.GET,
                                "/CREDIT-SERVICE/credits/auth")
                        .authenticated()

                        // Consultation d'un crédit
                        .pathMatchers(HttpMethod.GET,
                                "/CREDIT-SERVICE/credits/*")
                        .hasAnyAuthority("CLIENT", "CONSEILLER")

                        .pathMatchers(
                                HttpMethod.POST,
                                "/CUSTOMER-SERVICE/customers/telegram/generate-code"
                        )
                        .hasAuthority("CLIENT")

                        .pathMatchers(
                                HttpMethod.GET,
                                "/CREDIT-SERVICE/credits/dashboard"
                        )
                        .hasAuthority("CONSEILLER")

                        // Autres services
                        .pathMatchers("/CUSTOMER-SERVICE/**",
                                "/EBANK-SERVICE/**")
                        .hasAuthority("CONSEILLER")

                        .anyExchange().authenticated()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(
                                jwtAuthConverter))
                )

                .build();
    }
}
