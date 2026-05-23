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
@Sql("/test-data/StatisticsIntegrationTestData.sql")
public class StatisticsIntegrationTest {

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
    public void testGetStatistics() {
        when()
                .get("/statistics")
        .then()
                .statusCode(200)
                .body("content.totalRides", is(10))
                .body("content.classicBikeRides", is(6))
                .body("content.electricBikeRides", is(4))
                .body("content.classicBikePercentage", is(60.0F))
                .body("content.electricBikePercentage", is(40.0F))
                .body("content.memberRides", is(6))
                .body("content.casualRides", is(4))
                .body("content.memberPercentage", is(60.0F))
                .body("content.casualPercentage", is(40.0F))
                .body("content.averageRideDurationMinutes", is(34.5F))
                .body("content.mostUsedStartStation", not(isEmptyOrNullString()))
                .body("content.mostUsedEndStation", not(isEmptyOrNullString()));
    }

    @Test
    public void testGetStatisticsWithDateFilter() {
        when()
                .get("/statistics?from=2026-05-15&to=2026-05-16")
        .then()
                .statusCode(200)
                .body("content.totalRides", is(4)); // R4, R5, R6, R7
    }

    @Test
    public void testGetStationStatistics() {
        when()
                .get("/statistics/stations")
        .then()
                .statusCode(200)
                .body("content.topStartStations[0].rideCount", is(4)) // Station 1 has 4 rides
                .body("content.topEndStations[0].rideCount", is(4)) // Station 2 has 4 rides
                .body("content.busiestStations[0].rideCount", is(6)); // Station 1 and 2 have 6 total rides
    }

    @Test
    public void testGetRouteStatistics() {
        when()
                .get("/statistics/routes")
        .then()
                .statusCode(200)
                .body("count", is(8)) // 8 unique routes
                .body("items[0].rideCount", is(3)); // Route 1->2 has 3 rides
    }

    @Test
    public void testGetRouteStatisticsByUserType() {
        when()
                .get("/statistics/routes?userType=MEMBER")
        .then()
                .statusCode(200)
                .body("count", is(5))
                .body("items[0].rideCount", is(2)); // Route 1->2 has 2 MEMBER rides

        when()
                .get("/statistics/routes?userType=CASUAL")
        .then()
                .statusCode(200)
                .body("count", is(4))
                .body("items[0].rideCount", is(1));
    }

    @Test
    public void testGetDailyRideStatistics() {
        when()
                .get("/statistics/daily")
        .then()
                .statusCode(200)
                .body("items[0].date", is("2026-05-14"))
                .body("items[0].rideCount", is(3));
    }

    @Test
    public void testGetHourlyRideStatistics() {
        when()
                .get("/statistics/hours")
        .then()
                .statusCode(200)
                .body("items[0].rideCount", is(1)); // Hour 7 is first, has 1 ride
    }

    @Test
    public void testGetBikeTypeStatistics() {
        when()
                .get("/statistics/bike-types")
        .then()
                .statusCode(200)
                .body("count", is(2))
                .body("items[0].bikeType", is("CLASSIC_BIKE"))
                .body("items[0].rideCount", is(6))
                .body("items[0].percentage", is(60.0F))
                .body("items[1].bikeType", is("ELECTRIC_BIKE"))
                .body("items[1].rideCount", is(4))
                .body("items[1].percentage", is(40.0F))
                .body("items[1].averageRideDurationMinutes", is(23.75F));
    }

    @Test
    public void testGetUserTypeStatistics() {
        when()
                .get("/statistics/users")
        .then()
                .statusCode(200)
                .body("count", is(2))
                .body("items[0].userType", is("MEMBER"))
                .body("items[0].rideCount", is(6))
                .body("items[0].percentage", is(60.0F))
                .body("items[1].userType", is("CASUAL"))
                .body("items[1].rideCount", is(4))
                .body("items[1].percentage", is(40.0F))
                .body("items[1].averageRideDurationMinutes", is(35.0F));
    }

    @Test
    public void testGetDurationStatistics() {
        when()
                .get("/statistics/duration")
        .then()
                .statusCode(200)
                .body("content.averageRideDurationMinutes", is(34.5F))
                .body("content.shortestRideDurationMinutes", is(10.0F))
                .body("content.longestRideDurationMinutes", is(60.0F));
    }

    @Test
    public void testGetTopDayStatistics() {
        when()
                .get("/statistics/top-days")
        .then()
                .statusCode(200)
                .body("items[0].date", is("2026-05-14"))
                .body("items[0].rideCount", is(3));
    }

    @Test
    public void testGetWeekdayStatistics() {
        when()
                .get("/statistics/weekdays")
        .then()
                .statusCode(200)
                .body("items[0].dayOfWeek", is("MONDAY")) // Monday comes first
                .body("items[0].rideCount", is(1));
    }

    @Test
    public void testGetWeekendStatistics() {
        when()
                .get("/statistics/weekend")
        .then()
                .statusCode(200)
                .body("items[0].periodType", is("WEEKDAY"))
                .body("items[0].rideCount", is(6))
                .body("items[1].periodType", is("WEEKEND"))
                .body("items[1].rideCount", is(4));
    }

    @Test
    public void testGetHeatmapStatistics() {
        when()
                .get("/statistics/heatmap")
        .then()
                .statusCode(200)
                .body("items[0].rideCount", is(1)); // Mon 7h is first
    }

    @Test
    public void testGetDurationByHourStatistics() {
        when()
                .get("/statistics/duration-by-hour")
        .then()
                .statusCode(200)
                .body("items[0].hour", is(7)) // Hour 7 is first
                .body("items[0].averageRideDurationMinutes", is(45.0F));
    }

    @Test
    public void testGetDashboardStatistics() {
        when()
                .get("/statistics/dashboard")
        .then()
                .statusCode(200)
                .body("content.overview.totalRides", is(10))
                .body("content.dailyRides[0].date", is("2026-05-14"))
                .body("content.hourlyRides[0].rideCount", is(1)) // hour 7 is first
                .body("content.routes[0].rideCount", is(3))
                .body("content.bikeTypes[0].bikeType", is("CLASSIC_BIKE"))
                .body("content.userTypes[0].userType", is("MEMBER"))
                .body("content.duration.averageRideDurationMinutes", is(34.5F))
                .body("content.topDays[0].date", is("2026-05-14"))
                .body("content.weekdays[0].dayOfWeek", is("MONDAY")); // MONDAY is first
    }
}
