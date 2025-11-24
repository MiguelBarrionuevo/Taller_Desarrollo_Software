package bo.edu.ucb.microservices.core.notification.ms_notification.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Flux;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableReactiveMethodSecurity
public class SecurityConfig {

    // client_id del cliente de Keycloak que emite los tokens (p.ej. "gateway")
    @Value("${security.client-id:gateway}")
    private String securityClientId;

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(auth -> auth
                        // ---- Swagger/Health del micro ----
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers("/openapi/**").permitAll()
                        .pathMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**").permitAll()

                        // ---- Política de negocio (estilo ejemplo) ----
                        // Lecturas
                        .pathMatchers(HttpMethod.GET, "/v1/notification/**")
                        .hasAnyAuthority("ROLE_NOTIFICATION_READ")
                        // Escrituras
                        .pathMatchers(HttpMethod.POST, "/v1/notification/**")
                        .hasAuthority("ROLE_NOTIFICATION_WRITE")
                        .pathMatchers(HttpMethod.PUT, "/v1/notification/**")
                        .hasAuthority("ROLE_NOTIFICATION_WRITE")
                        .pathMatchers(HttpMethod.DELETE, "/v1/notification/**")
                        .hasAuthority("ROLE_NOTIFICATION_WRITE")

                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .build();
    }

    /**
     * Convierte roles de *realm*:
     *   realm_access.roles = ["NOTIFICATION_READ", "NOTIFICATION_WRITE"]
     * a GrantedAuthority con prefijo ROLE_ (ROLE_NOTIFICATION_READ / ROLE_NOTIFICATION_WRITE).
     */
    @Bean
    public ReactiveJwtAuthenticationConverter jwtAuthenticationConverter() {
        var converter = new ReactiveJwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess == null) return Flux.empty();

            @SuppressWarnings("unchecked")
            Collection<String> roles = (Collection<String>) realmAccess.get("roles");
            if (roles == null) return Flux.empty();

            var authorities = roles.stream()
                    .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r) // -> ROLE_NOTIFICATION_*
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toSet());

            return Flux.fromIterable(authorities);
        });
        return converter;
    }
}
