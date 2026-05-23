package cz.mendelu.bikesharing.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String keycloakIssuerUri;

    public static final String OAUTH_SCHEME_NAME = "keycloak_auth";

    @Bean
    public OpenAPI bikeSharingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Bike Sharing API")
                        .description("API for bike-sharing rides, stations, users, and statistics.")
                        .version("1.0"))
                .addSecurityItem(
                        new SecurityRequirement().addList(OAUTH_SCHEME_NAME)
                )
                .components(new Components()
                        .addSecuritySchemes(OAUTH_SCHEME_NAME, new SecurityScheme()
                                .type(SecurityScheme.Type.OAUTH2)
                                .description("Log in with your Keycloak credentials (username/password) directly inside Swagger UI.")
                                .flows(new OAuthFlows().password(new OAuthFlow()
                                        .tokenUrl(keycloakIssuerUri + "/protocol/openid-connect/token")))));
    }
}
