
package benakka.gatewayservice.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Component
public class JwtAuthConverter implements Converter<Jwt, Mono<AbstractAuthenticationToken>> {

    @Override
    public Mono<AbstractAuthenticationToken> convert(Jwt jwt) {

        System.out.println("========== JWT CONVERTER APPELE ==========");
        System.out.println("Username : " + jwt.getSubject());

        Map<String, Object> realmAccess =
                jwt.getClaimAsMap("realm_access");

        List<String> roles = realmAccess == null
                ? List.of()
                : (List<String>) realmAccess.getOrDefault(
                "roles", List.of()
        );

        System.out.println("Roles JWT : " + roles);

        Collection<SimpleGrantedAuthority> authorities =
                roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();

        return Mono.just(
                new JwtAuthenticationToken(jwt, authorities)
        );
    }
}
