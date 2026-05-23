package cz.mendelu.bikesharing.domain.station;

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
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
public class StationIntegrationTest {

    private final static String BASE_URI = "http://localhost";

    @LocalServerPort
    private int port;

    @Autowired
    private AuthHelper auth;

    @BeforeEach
    public void configureRestAssured() {
        RestAssured.reset();
        RestAssured.baseURI = BASE_URI;
        RestAssured.port = port;
    }

    @Test
    public void testGetAllStations() {
        when()
                .get("/stations")
        .then()
                .statusCode(200)
                .body("items.size()", is(2))
                .body("items.id", containsInAnyOrder(1, 2))
                .body("items.stationId", containsInAnyOrder("100", "101"))
                .body("items.name", containsInAnyOrder("Hlavní nádraží", "Náměstí Svobody"));
    }

    @Test
    public void testGetStationById() {
        when()
                .get("/stations/1")
        .then()
                .statusCode(200)
                .body("content.id", is(1))
                .body("content.stationId", is("100"))
                .body("content.name", is("Hlavní nádraží"));
    }

    @Test
    public void testGetStationById_NotFound() {
        when()
                .get("/stations/999")
        .then()
                .statusCode(404);
    }

    @Test
    public void testCreateStation() {
        var token = auth.login("admin-user");
        var newStation = new StationRequest("Zelný trh", "102");

        int id = given()
                .auth().oauth2(token)
                .contentType(ContentType.JSON)
                .body(newStation)
        .when()
                .post("/stations")
        .then()
                .statusCode(201)
        .extract()
                .path("content.id");

        when()
                .get("/stations/" + id)
        .then()
                .statusCode(200)
                .body("content.id", is(id))
                .body("content.name", is("Zelný trh"))
                .body("content.stationId", is("102"));
    }

    @Test
    public void testCreateStation_Unauthorized() {
        // POST without token should return 401
        var newStation = new StationRequest("Zelný trh", "102");

        given()
                .contentType(ContentType.JSON)
                .body(newStation)
        .when()
                .post("/stations")
        .then()
                .statusCode(401);
    }

    @Test
    public void testUpdateStation() {
        var token = auth.login("admin-user");
        var updatedStation = new StationRequest("Hlavní nádraží updated", "100");

        given()
                .auth().oauth2(token)
                .contentType(ContentType.JSON)
                .body(updatedStation)
        .when()
                .put("/stations/1")
        .then()
                .statusCode(202);

        when()
                .get("/stations/1")
        .then()
                .statusCode(200)
                .body("content.name", is("Hlavní nádraží updated"));
    }

    @Test
    public void testUpdateStation_NotFound() {
        var token = auth.login("admin-user");
        var updatedStation = new StationRequest("Hlavní nádraží updated", "100");

        given()
                .auth().oauth2(token)
                .contentType(ContentType.JSON)
                .body(updatedStation)
        .when()
                .put("/stations/999")
        .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteStation() {
        var token = auth.login("admin-user");

        given()
                .auth().oauth2(token)
        .when()
                .delete("/stations/1")
        .then()
                .statusCode(204);

        when()
                .get("/stations/1")
        .then()
                .statusCode(404);
    }
}