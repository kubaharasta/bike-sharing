package cz.mendelu.bikesharing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Component
public class PrincipalFactory {

    @Value("${keycloak.client-id}")
    private String keycloakClientId;

    public Principal of(Jwt jwt) {
        List<String> roles = List.of();

        Map<String, Map<String, List<String>>> resourceAccess = jwt.getClaim("resource_access");
        
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> realmRoles) {
            roles = new java.util.ArrayList<>(realmRoles.stream().filter(String.class::isInstance).map(String.class::cast).toList());
        } else {
            roles = new java.util.ArrayList<>();
        }
        
        if (resourceAccess != null && resourceAccess.containsKey(keycloakClientId)) {
            Map<String, List<String>> clientRoles = resourceAccess.get(keycloakClientId);
            if (clientRoles != null && clientRoles.get("roles") != null) {
                roles.addAll(clientRoles.get("roles"));
            }
        }

        PricingPlan plan = PricingPlan.forRoles(roles);

        return new Principal(
                jwt.getSubject(),
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("email"),
                jwt.getClaimAsString("name"),
                jwt.getClaimAsString("given_name"),
                jwt.getClaimAsString("family_name"),
                roles,
                plan
        );
    }
}
