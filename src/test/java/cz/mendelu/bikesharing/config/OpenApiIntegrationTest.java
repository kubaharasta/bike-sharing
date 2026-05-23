package cz.mendelu.bikesharing.config;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class OpenApiIntegrationTest {

    private final static String BASE_URI = "http://localhost";

    @LocalServerPort
    private int port;

    @BeforeEach
    public void configureRestAssured() {
        RestAssured.reset();
        RestAssured.baseURI = BASE_URI;
        RestAssured.port = port;
    }

    @Test
    public void testOpenApiContainsBearerAuthSecurityScheme() {
        when()
                .get("/api-docs")
        .then()
                .statusCode(200)
                .body("components.securitySchemes.keycloak_auth.type", is("oauth2"))
                .body("components.securitySchemes.keycloak_auth.flows.password.tokenUrl", notNullValue());
    }

    @Test
    public void testProtectedCrudOperationsRequireBearerAuthInOpenApi() {
        when()
                .get("/api-docs")
        .then()
                .statusCode(200)
                .body("paths.'/rides'.post.security[0].keycloak_auth", notNullValue())
                .body("paths.'/rides/{id}'.put.security[0].keycloak_auth", notNullValue())
                .body("paths.'/rides/{id}'.delete.security[0].keycloak_auth", notNullValue())
                .body("paths.'/stations'.post.security[0].keycloak_auth", notNullValue())
                .body("paths.'/stations/{id}'.put.security[0].keycloak_auth", notNullValue())
                .body("paths.'/stations/{id}'.delete.security[0].keycloak_auth", notNullValue());
    }
}
