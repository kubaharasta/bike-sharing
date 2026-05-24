package cz.mendelu.bikesharing.domain.statistics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.Duration;
import java.time.LocalDate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

@Tag("performance")
@ActiveProfiles("test")
@SpringBootTest(properties = {
        "debug=false",
        "logging.level.org.springframework=INFO",
        "logging.level.org.springframework.jdbc.core=INFO",
        "logging.level.org.springframework.security=INFO"
})
@Sql(scripts = "/test-data/cleanup.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/test-data/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class StatisticsPerformanceTest {

    private static final int ROW_COUNT = Integer.getInteger("performance.rows", 100_000);
    private static final long MAX_DASHBOARD_MILLIS = Long.getLong("performance.maxDashboardMillis", 3_000L);
    private static final LocalDate FROM = LocalDate.of(2026, 4, 1);
    private static final LocalDate TO = LocalDate.of(2026, 4, 30);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private StatisticsService statisticsService;

    @BeforeEach
    void prepareMonthlyDataset() {
        insertStations();
        insertRides();
    }

    @Test
    void dashboardStatisticsShouldHandleMonthlyDatasetQuickly() {
        StatisticsResponse.DashboardStatistics dashboard = timed(
                "dashboard statistics for " + ROW_COUNT + " rides",
                () -> assertTimeoutPreemptively(
                        Duration.ofMillis(MAX_DASHBOARD_MILLIS),
                        () -> statisticsService.getDashboardStatistics(FROM, TO, 10)
                )
        );

        assertEquals(ROW_COUNT, dashboard.getOverview().getTotalRides());
        assertEquals(30, dashboard.getDailyRides().size());
        assertEquals(24, dashboard.getHourlyRides().size());
        assertEquals(10, dashboard.getRoutes().size());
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
                    user_type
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
                       case when ride_number % 4 = 0 then 'CASUAL' else 'MEMBER' end
                from generate_series(1, ?) ride_number
                """, ROW_COUNT);
    }

    private <T> T timed(String label, Supplier<T> operation) {
        long startedAt = System.nanoTime();
        T result = operation.get();
        long elapsedMillis = Duration.ofNanos(System.nanoTime() - startedAt).toMillis();
        System.out.printf("Performance: %s took %d ms%n", label, elapsedMillis);
        return result;
    }
}
