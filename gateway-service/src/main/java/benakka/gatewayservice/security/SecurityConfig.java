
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

                        // Crédit
                        .pathMatchers(HttpMethod.POST, "/credits/add")
                        .hasAuthority("CLIENT")

                        .pathMatchers(HttpMethod.GET, "/credits/my-credits")
                        .hasAuthority("CLIENT")

                        .pathMatchers("/credits/all")
                        .hasAuthority("CONSEILLER")

                        .pathMatchers("/credits/decision/**")
                        .hasAuthority("CONSEILLER")

                        // Autres endpoints : utilisateur authentifié
                        .pathMatchers("/customers/**", "/accounts/**")
                        .authenticated()

                        // Tout le reste nécessite une authentification
                        .anyExchange()
                        .authenticated()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(new JwtAuthConverter()))
                )

                .build();
    }
}
