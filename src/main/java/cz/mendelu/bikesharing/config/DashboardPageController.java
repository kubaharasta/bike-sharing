package cz.mendelu.bikesharing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class DashboardPageController {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String keycloakIssuerUri;

    @Value("${keycloak.client-id}")
    private String keycloakClientId;

    /**
     * Login page - publicly accessible to everyone.
     * If the user already holds a valid token (handled on the JS side),
     * they will be automatically redirected to /dashboard.
     */
    @GetMapping("/")
    public String login(Model model) {
        addKeycloakConfig(model);
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);

        model.addAttribute("pageTitle", "Bike Sharing Dashboard");
        model.addAttribute("apiEndpoint", "/statistics/dashboard");
        model.addAttribute("defaultFrom", from);
        model.addAttribute("defaultTo", to);
        addKeycloakConfig(model);

        return "dashboard";
    }

    /**
     * Injects the Keycloak configuration into the Thymeleaf model.
     * These variables are used in HTML data attributes to initialize keycloak-auth.js.
     */
    private void addKeycloakConfig(Model model) {
        String keycloakUrl = keycloakIssuerUri.replaceAll("/realms/.*", "");
        String realm = keycloakIssuerUri.replaceAll(".*/realms/", "");

        model.addAttribute("keycloakUrl", keycloakUrl);
        model.addAttribute("keycloakRealm", realm);
        model.addAttribute("keycloakClient", keycloakClientId);
    }
}
