package cz.mendelu.bikesharing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Configuration
@Profile("test")
public class TestJwtDecoderConfig {

    @Bean
    @Primary
    public JwtDecoder testJwtDecoder() {
        return token -> {
            if ("admin-token".equals(token)) {
                return jwt(token, "admin-user", List.of("USER", "ADMIN"));
            }
            return jwt(token, "user", List.of("USER"));
        };
    }

    private Jwt jwt(String token, String username, List<String> roles) {
        Instant now = Instant.now();
        return Jwt.withTokenValue(token)
                .header("alg", "none")
                .subject(username + "-id")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .claim("preferred_username", username)
                .claim("email", username + "@example.com")
                .claim("name", username)
                .claim("given_name", username)
                .claim("family_name", "Test")
                .claim("realm_access", Map.of("roles", roles))
                .claim("resource_access", Map.of("web-app", Map.of("roles", roles)))
                .build();
    }
}
