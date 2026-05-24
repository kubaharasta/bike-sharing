package cz.mendelu.bikesharing.domain.user;

import cz.mendelu.bikesharing.utils.AuthHelper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
public class UserIntegrationTest {

    @Autowired
    private AuthHelper auth;

    private final static String BASE_URI = "http://localhost";

    @LocalServerPort
    private int port;

    @BeforeEach
    public void configureRestAssured() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.port = port;
    }

    @Test
    public void testGetUsers() {
        var user = auth.login("admin-user");

        given()
                .auth().oauth2(user)
                .when()
                .get("/users")
                .then()
                .statusCode(200)
                .body("items.size()", greaterThanOrEqualTo(2))
                .body("items.firstName", hasItems("Admin", "Marie"))
                .body("items.lastName", hasItems("User", "Novakova"))
                .body("items.email", hasItems("admin@example.com", "marie@example.com"));
    }

    @Test
    public void testGetUserById() {
        var user = auth.login("admin-user");

        given()
                .auth().oauth2(user)
                .when()
                .get("/users/11111111-1111-1111-1111-111111111111")
                .then()
                .statusCode(200)
                .body("content.firstName", is("Admin"))
                .body("content.lastName", is("User"))
                .body("content.email", is("admin@example.com"));
    }

    @Test
    public void testGetUserById_NotFound() {
        var user = auth.login("admin-user");

        given()
                .auth().oauth2(user)
                .when()
                .get("/users/99999999-9999-9999-9999-999999999999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testCreateUser() {
        var user = auth.login("admin-user");

        BikeUserRequest userRequest = new BikeUserRequest();
        userRequest.setKeycloakId("k-new");
        userRequest.setFirstName("John");
        userRequest.setLastName("Doe");
        userRequest.setEmail("john.doe@example.com");

        String id = given()
                .auth().oauth2(user)
                .contentType(ContentType.JSON)
                .body(userRequest)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .extract()
                .path("content.id");

        given()
                .auth().oauth2(user)
                .when()
                .get("/users/" + id)
                .then()
                .statusCode(200)
                .body("content.firstName", is("John"))
                .body("content.lastName", is("Doe"))
                .body("content.email", is("john.doe@example.com"));
    }

    @Test
    public void testCreateUser_BadRequest() {
        var user = auth.login("admin-user");
        
        BikeUserRequest userRequest = new BikeUserRequest();
        userRequest.setKeycloakId(""); // Empty keycloak ID should trigger validation error

        given()
                .auth().oauth2(user)
                .contentType(ContentType.JSON)
                .body(userRequest)
                .when()
                .post("/users")
                .then()
                .statusCode(400);
    }

    @Test
    public void testCreateUser_Unauthenticated() {
        BikeUserRequest userRequest = new BikeUserRequest();
        userRequest.setKeycloakId("k-new");
        userRequest.setFirstName("John");

        given()
                .contentType(ContentType.JSON)
                .body(userRequest)
                .when()
                .post("/users")
                .then()
                .statusCode(401);
    }

    @Test
    public void testCreateUser_InsufficientPermissions() {
        var user = auth.login("user"); // Not an admin
        
        BikeUserRequest userRequest = new BikeUserRequest();
        userRequest.setKeycloakId("k-new");
        userRequest.setFirstName("John");

        given()
                .auth().oauth2(user)
                .contentType(ContentType.JSON)
                .body(userRequest)
                .when()
                .post("/users")
                .then()
                .statusCode(403);
    }

    @Test
    public void testDeleteUser() {
        var user = auth.login("admin-user");

        given()
                .auth().oauth2(user)
                .when()
                .delete("/users/11111111-1111-1111-1111-111111111111")
                .then()
                .statusCode(204);

        // user is deleted
        given().auth().oauth2(user)
                .when().get("/users/11111111-1111-1111-1111-111111111111").then().statusCode(404);
    }
}