package com.library.composite.config;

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

    @Value("${security.client-id:libraryApi}")
    private String securityClientId;

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(auth -> auth
                        // Swagger/Health/OpenAPI
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers("/openapi/**").permitAll()
                        .pathMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**", "/webjars/**").permitAll()

                        // Composite endpoints - requiere al menos lectura
                        .pathMatchers(HttpMethod.GET, "/library/**")
                        .hasAnyAuthority("ROLE_BOOK_READ", "ROLE_LOAN_READ", "ROLE_ADMIN")
                        .pathMatchers(HttpMethod.POST, "/library/**")
                        .hasAnyAuthority("ROLE_BOOK_WRITE", "ROLE_LOAN_WRITE", "ROLE_ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/library/**")
                        .hasAnyAuthority("ROLE_BOOK_WRITE", "ROLE_LOAN_WRITE", "ROLE_ADMIN")
                        .pathMatchers(HttpMethod.DELETE, "/library/**")
                        .hasAnyAuthority("ROLE_BOOK_WRITE", "ROLE_LOAN_WRITE", "ROLE_ADMIN")

                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .build();
    }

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
                    .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toSet());

            return Flux.fromIterable(authorities);
        });
        return converter;
    }
}
