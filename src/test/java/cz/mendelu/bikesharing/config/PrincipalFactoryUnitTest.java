package cz.mendelu.bikesharing.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;

public class PrincipalFactoryUnitTest {

    @Test
    public void testOfMapsJwtClaimsAndRealmRoles() {
        PrincipalFactory factory = principalFactory();
        Jwt jwt = jwt(
                "user-1",
                Map.of("roles", List.of("USER")),
                Map.of()
        );

        Principal principal = factory.of(jwt);

        assertThat(principal.getId(), is("user-1"));
        assertThat(principal.getUsername(), is("john"));
        assertThat(principal.getEmail(), is("john@example.com"));
        assertThat(principal.getName(), is("John Doe"));
        assertThat(principal.getFirstName(), is("John"));
        assertThat(principal.getLastName(), is("Doe"));
        assertThat(principal.getRoles(), containsInAnyOrder("USER"));
        assertThat(principal.getPricingPlan().getRateLimit(), is(1000));
    }

    @Test
    public void testOfCombinesRealmAndClientRolesAndUsesAdminPlan() {
        PrincipalFactory factory = principalFactory();
        Jwt jwt = jwt(
                "admin-1",
                Map.of("roles", List.of("USER")),
                Map.of("web-app", Map.of("roles", List.of("ADMIN")))
        );

        Principal principal = factory.of(jwt);

        assertThat(principal.getRoles(), containsInAnyOrder("USER", "ADMIN"));
        assertThat(principal.getPricingPlan().getRateLimit(), is(10000));
    }

    @Test
    public void testOfUsesFreePlanWhenRolesAreMissing() {
        PrincipalFactory factory = principalFactory();
        Jwt jwt = jwt("anonymous-1", null, Map.of());

        Principal principal = factory.of(jwt);

        assertThat(principal.getRoles().isEmpty(), is(true));
        assertThat(principal.getPricingPlan().getRateLimit(), is(10));
    }

    private PrincipalFactory principalFactory() {
        PrincipalFactory factory = new PrincipalFactory();
        ReflectionTestUtils.setField(factory, "keycloakClientId", "web-app");
        return factory;
    }

    private Jwt jwt(String subject, Map<String, Object> realmAccess, Map<String, Object> resourceAccess) {
        var builder = Jwt.withTokenValue("token-" + subject)
                .header("alg", "none")
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .claim("preferred_username", "john")
                .claim("email", "john@example.com")
                .claim("name", "John Doe")
                .claim("given_name", "John")
                .claim("family_name", "Doe")
                .claim("resource_access", resourceAccess);

        if (realmAccess != null) {
            builder.claim("realm_access", realmAccess);
        }

        return builder.build();
    }
}
