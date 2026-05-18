package cz.mendelu.bikesharing.domain.statistics;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.hamcrest.Matchers.not;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
public class StatisticsIntegrationTest {

    private final static String BASE_URI = "http://localhost";

    @LocalServerPort
    private int port;

    @BeforeEach
    public void configureRestAssured() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.port = port;
    }

    @Test
    public void testGetStatistics() {
        when()
                .get("/statistics")
        .then()
                .statusCode(200)
                .body("content.totalRides", is(1))
                .body("content.classicBikeRides", is(1))
                .body("content.electricBikeRides", is(0))
                .body("content.memberRides", is(1))
                .body("content.casualRides", is(0))
                .body("content.averageRideDurationMinutes", is(30.0F))
                .body("content.mostUsedStartStation", not(isEmptyOrNullString()))
                .body("content.mostUsedEndStation", not(isEmptyOrNullString()));
    }
}
