package cz.mendelu.bikesharing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.net.Proxy;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${keycloak.client-id}")
    private String keycloakClientId;

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
    private String jwkSetUri;

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder
            .withJwkSetUri(jwkSetUri)
            .restOperations(restTemplateWithoutProxy())
            .build();
        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(issuerUri);
        jwtDecoder.setJwtValidator(issuerValidator);
        return jwtDecoder;
    }

    private RestTemplate restTemplateWithoutProxy() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setProxy(Proxy.NO_PROXY);
        return new RestTemplate(requestFactory);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/**"))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/styles.css", "/app.js", "/keycloak-auth.js", "/favicon.ico", "/error").permitAll()
                .requestMatchers("/swagger", "/swagger/**", "/swagger-ui/**", "/api-docs/**", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/rides/**", "/stations/**", "/statistics/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/stations/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/rides/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/stations/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/rides/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/stations/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/rides/**").authenticated()
                .requestMatchers("/users/**").hasAnyRole("USER", "ADMIN")
                // auth solved by JS (Keycloak redirect)
                .requestMatchers("/dashboard").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );
        return http.build();
    }

    private Converter<Jwt, ? extends AbstractAuthenticationToken> jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::extractKeycloakRoles);
        return converter;
    }

    private Collection<GrantedAuthority> extractKeycloakRoles(Jwt jwt) {
        return Stream.concat(
                getRealmRoles(jwt).stream(),
                getClientRoles(jwt).stream()
            )
            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
            .map(GrantedAuthority.class::cast)
            .toList();
    }

    private Collection<String> getRealmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        return getRoles(realmAccess);
    }

    private Collection<String> getClientRoles(Jwt jwt) {
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess == null || !resourceAccess.containsKey(keycloakClientId)) {
            return Collections.emptyList();
        }

        Object clientAccess = resourceAccess.get(keycloakClientId);
        if (!(clientAccess instanceof Map<?, ?> clientAccessMap)) {
            return Collections.emptyList();
        }

        return getRoles(clientAccessMap);
    }

    private Collection<String> getRoles(Map<?, ?> accessMap) {
        if (accessMap == null || !(accessMap.get("roles") instanceof Collection<?> roles)) {
            return Collections.emptyList();
        }

        return roles.stream()
            .filter(String.class::isInstance)
            .map(String.class::cast)
            .toList();
    }
}
