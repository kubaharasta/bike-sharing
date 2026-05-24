package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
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

import java.util.Date;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
public class RideIntegrationTest {

    private final static String BASE_URI = "http://localhost";

    @LocalServerPort
    private int port;

    @Autowired
    private AuthHelper auth;

    @BeforeEach
    public void configureRestAssured() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.port = port;
    }

    @Test
    public void testGetAllRides() {
        when()
                .get("/rides")
        .then()
                .statusCode(200)
                .body("totalElements", is(1))
                .body("content.id", containsInAnyOrder(1))
                .body("content.externalRideId", containsInAnyOrder("RIDE-001"))
                .body("content.bikeType", containsInAnyOrder("CLASSIC_BIKE"));
    }

    @Test
    public void testGetRideById() {
        var token = auth.login("admin-user");
        given()
                .auth().oauth2(token)
        .when()
                .get("/rides/1")
        .then()
                .statusCode(200)
                .body("content.id", is(1))
                .body("content.externalRideId", is("RIDE-001"))
                .body("content.startStationId", is(1))
                .body("content.endStationId", is(2));
    }

    @Test
    public void testGetRideById_NotFound() {
        var token = auth.login("admin-user");
        given()
                .auth().oauth2(token)
        .when()
                .get("/rides/999")
        .then()
                .statusCode(404);
    }

    @Test
    public void testCreateRide() {
        var token = auth.login("admin-user");
        var newRide = new RideRequest("RIDE-NEW", BikeType.ELECTRIC_BIKE, new Date(), new Date(), UserType.CASUAL, 1L, 2L, 49.0, 16.0, 49.1, 16.1);

        int id = given()
                .auth().oauth2(token)
                .contentType(ContentType.JSON)
                .body(newRide)
        .when()
                .post("/rides")
        .then()
                .statusCode(201)
        .extract()
                .path("content.id");

        given()
                .auth().oauth2(token)
        .when()
                .get("/rides/" + id)
        .then()
                .statusCode(200)
                .body("content.id", is(id))
                .body("content.externalRideId", is("RIDE-NEW"))
                .body("content.bikeType", is("ELECTRIC_BIKE"));
    }

    @Test
    public void testCreateRide_Unauthorized() {
        // POST without token should return 401
        var newRide = new RideRequest("RIDE-NEW", BikeType.ELECTRIC_BIKE, new Date(), new Date(), UserType.CASUAL, 1L, 2L, 49.0, 16.0, 49.1, 16.1);

        given()
                .contentType(ContentType.JSON)
                .body(newRide)
        .when()
                .post("/rides")
        .then()
                .statusCode(401);
    }

    @Test
    public void testCreateRide_StationNotFound() {
        var token = auth.login("admin-user");
        var newRide = new RideRequest("RIDE-NEW", BikeType.ELECTRIC_BIKE, new Date(), new Date(), UserType.CASUAL, 999L, 2L, 49.0, 16.0, 49.1, 16.1);

        given()
                .auth().oauth2(token)
                .contentType(ContentType.JSON)
                .body(newRide)
        .when()
                .post("/rides")
        .then()
                .statusCode(404);
    }

    @Test
    public void testUpdateRide() {
        var token = auth.login("admin-user");
        var updatedRide = new RideRequest("RIDE-001-UPDATED", BikeType.CLASSIC_BIKE, new Date(), new Date(), UserType.MEMBER, 2L, 1L, 49.0, 16.0, 49.1, 16.1);

        given()
                .auth().oauth2(token)
                .contentType(ContentType.JSON)
                .body(updatedRide)
        .when()
                .put("/rides/1")
        .then()
                .statusCode(202);

        given()
                .auth().oauth2(token)
        .when()
                .get("/rides/1")
        .then()
                .statusCode(200)
                .body("content.externalRideId", is("RIDE-001-UPDATED"))
                .body("content.startStationId", is(2))
                .body("content.endStationId", is(1));
    }

    @Test
    public void testUpdateRide_NotFound() {
        var token = auth.login("admin-user");
        var updatedRide = new RideRequest("RIDE-001-UPDATED", BikeType.CLASSIC_BIKE, new Date(), new Date(), UserType.MEMBER, 2L, 1L, 49.0, 16.0, 49.1, 16.1);

        given()
                .auth().oauth2(token)
                .contentType(ContentType.JSON)
                .body(updatedRide)
        .when()
                .put("/rides/999")
        .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteRide() {
        var token = auth.login("admin-user");

        given()
                .auth().oauth2(token)
        .when()
                .delete("/rides/1")
        .then()
                .statusCode(204);

        given()
                .auth().oauth2(token)
        .when()
                .get("/rides/1")
        .then()
                .statusCode(404);
    }
}