package cz.mendelu.bikesharing;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.Duration;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("performance")
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "debug=false",
        "logging.level.org.springframework=INFO",
        "logging.level.org.springframework.jdbc.core=INFO",
        "logging.level.org.springframework.security=INFO"
})
@Sql(scripts = "/test-data/cleanup.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/test-data/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class EndpointPerformanceTest {

    private static final int ROW_COUNT = Integer.getInteger("performance.rows", 100_000);
    private static final int RELATED_ROW_COUNT = Integer.getInteger("performance.relatedRows", 1_000);
    private static final long MAX_ENDPOINT_MILLIS = Long.getLong("performance.maxEndpointMillis", 10_000L);
    private static final String DATE_RANGE = "from=2026-04-01&to=2026-04-30";
    private static final List<Endpoint> ENDPOINTS = List.of(
            new Endpoint("defects list", "/defects", true),
            new Endpoint("defect detail", "/defects/1", true),
            new Endpoint("evaluations list", "/evaluation", true),
            new Endpoint("evaluation detail", "/evaluation/1", true),
            new Endpoint("rides page", "/rides?size=20"),
            new Endpoint("ride detail", "/rides/1"),
            new Endpoint("stations list", "/stations"),
            new Endpoint("station detail", "/stations/1"),
            new Endpoint("users list", "/users", true),
            new Endpoint("user detail", "/users/11111111-1111-1111-1111-111111111111", true),
            new Endpoint("overview", "/statistics?" + DATE_RANGE),
            new Endpoint("statistics stations", "/statistics/stations?" + DATE_RANGE + "&limit=10"),
            new Endpoint("statistics routes", "/statistics/routes?" + DATE_RANGE + "&limit=10"),
            new Endpoint("statistics daily rides", "/statistics/daily?" + DATE_RANGE),
            new Endpoint("statistics hourly rides", "/statistics/hours?" + DATE_RANGE),
            new Endpoint("statistics bike types", "/statistics/bike-types?" + DATE_RANGE),
            new Endpoint("statistics user types", "/statistics/users?" + DATE_RANGE),
            new Endpoint("statistics duration", "/statistics/duration?" + DATE_RANGE),
            new Endpoint("statistics top days", "/statistics/top-days?" + DATE_RANGE + "&limit=10"),
            new Endpoint("statistics weekdays", "/statistics/weekdays?" + DATE_RANGE),
            new Endpoint("statistics weekend", "/statistics/weekend?" + DATE_RANGE),
            new Endpoint("statistics heatmap", "/statistics/heatmap?" + DATE_RANGE),
            new Endpoint("statistics duration by hour", "/statistics/duration-by-hour?" + DATE_RANGE),
            new Endpoint("statistics dashboard", "/statistics/dashboard?" + DATE_RANGE + "&limit=10")
    );

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void prepareMonthlyDataset() {
        RestAssured.reset();
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        insertStations();
        insertUsers();
        insertRides();
        insertDefects();
        insertEvaluations();
    }

    @Test
    void getEndpointsShouldHandleMonthlyDatasetQuickly() {
        warmUpApplication();

        for (Endpoint endpoint : ENDPOINTS) {
            timedEndpoint(endpoint);
        }
    }

    private void insertStations() {
        jdbcTemplate.update("""
                insert into station (id, external_station_id, name)
                select station_number,
                       'PERF-STATION-' || station_number,
                       'Performance Station ' || station_number
                from generate_series(1, 50) station_number
                """);
    }

    private void insertRides() {
        jdbcTemplate.update("""
                insert into ride (
                    id,
                    external_ride_id,
                    bike_type,
                    started_at,
                    ended_at,
                    start_station_id,
                    end_station_id,
                    start_lat,
                    start_lng,
                    end_lat,
                    end_lng,
                    user_type,
                    user_id
                )
                select ride_number,
                       'PERF-RIDE-' || ride_number,
                       case when ride_number % 3 = 0 then 'ELECTRIC_BIKE' else 'CLASSIC_BIKE' end,
                       timestamp '2026-04-01 00:00:00'
                           + ((ride_number - 1) % 30) * interval '1 day'
                           + ((ride_number - 1) % 24) * interval '1 hour',
                       timestamp '2026-04-01 00:00:00'
                           + ((ride_number - 1) % 30) * interval '1 day'
                           + ((ride_number - 1) % 24) * interval '1 hour'
                           + (10 + (ride_number % 50)) * interval '1 minute',
                       ((ride_number - 1) % 50) + 1,
                       (ride_number % 50) + 1,
                       41.8700 + (ride_number % 50) * 0.001,
                       -87.6300 - (ride_number % 50) * 0.001,
                       41.8800 + (ride_number % 50) * 0.001,
                       -87.6400 - (ride_number % 50) * 0.001,
                       case when ride_number % 4 = 0 then 'CASUAL' else 'MEMBER' end,
                       case
                           when ride_number % 2 = 0 then '11111111-1111-1111-1111-111111111111'::uuid
                           else '22222222-2222-2222-2222-222222222222'::uuid
                       end
                from generate_series(1, ?) ride_number
                """, ROW_COUNT);
    }

    private void insertUsers() {
        jdbcTemplate.update("""
                insert into bike_user (id, keycloak_id, first_name, last_name, email) values
                ('11111111-1111-1111-1111-111111111111', 'perf-admin', 'Performance', 'Admin', 'perf-admin@example.com'),
                ('22222222-2222-2222-2222-222222222222', 'perf-user', 'Performance', 'User', 'perf-user@example.com')
                """);
    }

    private void insertDefects() {
        jdbcTemplate.update("""
                insert into defect (id, ride_id, description, is_fixed)
                select defect_number,
                       defect_number,
                       'Performance defect ' || defect_number,
                       defect_number % 2 = 0
                from generate_series(1, ?) defect_number
                """, Math.min(RELATED_ROW_COUNT, ROW_COUNT));
    }

    private void insertEvaluations() {
        jdbcTemplate.update("""
                insert into evaluation (id, ride_id, rating, description)
                select evaluation_number,
                       evaluation_number,
                       (evaluation_number % 5) + 1,
                       'Performance evaluation ' || evaluation_number
                from generate_series(1, ?) evaluation_number
                """, Math.min(RELATED_ROW_COUNT, ROW_COUNT));
    }

    private void timedEndpoint(Endpoint endpoint) {
        long startedAt = System.nanoTime();
        Response response = request(endpoint)
                .when()
                .get(endpoint.path())
                .then()
                .statusCode(200)
                .extract()
                .response();
        long elapsedMillis = Duration.ofNanos(System.nanoTime() - startedAt).toMillis();
        System.out.printf(
                "Performance: GET %s (%s) for %d rides took %d ms, response size %d bytes%n",
                endpoint.path(),
                endpoint.name(),
                ROW_COUNT,
                elapsedMillis,
                response.asByteArray().length
        );
        assertTrue(
                elapsedMillis <= MAX_ENDPOINT_MILLIS,
                () -> "GET " + endpoint.path() + " took " + elapsedMillis
                        + " ms, expected at most " + MAX_ENDPOINT_MILLIS + " ms"
        );
    }

    private RequestSpecification request(Endpoint endpoint) {
        RequestSpecification request = given();
        if (endpoint.admin()) {
            request.auth().oauth2("admin-token");
        }
        return request;
    }

    private void warmUpApplication() {
        given()
                .when()
                .get("/statistics/dashboard?" + DATE_RANGE + "&limit=1")
                .then()
                .statusCode(200);
    }

    private record Endpoint(String name, String path, boolean admin) {
        private Endpoint(String name, String path) {
            this(name, path, false);
        }
    }
}
