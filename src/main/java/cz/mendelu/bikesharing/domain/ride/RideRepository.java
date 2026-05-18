package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface RideRepository extends JpaRepository<Ride, Long> {

    long countByBikeType(BikeType bikeType);

    long countByUserType(UserType userType);

    @Query("""
            SELECT COUNT(r)
            FROM Ride r
            WHERE r.startedAt >= :from
              AND r.startedAt < :to
            """)
    long countRides(@Param("from") Date from, @Param("to") Date to);

    @Query("""
            SELECT COUNT(r)
            FROM Ride r
            WHERE r.bikeType = :bikeType
              AND r.startedAt >= :from
              AND r.startedAt < :to
            """)
    long countByBikeTypeAndPeriod(
            @Param("bikeType") BikeType bikeType,
            @Param("from") Date from,
            @Param("to") Date to
    );

    @Query("""
            SELECT COUNT(r)
            FROM Ride r
            WHERE r.userType = :userType
              AND r.startedAt >= :from
              AND r.startedAt < :to
            """)
    long countByUserTypeAndPeriod(
            @Param("userType") UserType userType,
            @Param("from") Date from,
            @Param("to") Date to
    );

    @Query(
            value = "SELECT COALESCE(AVG(EXTRACT(EPOCH FROM (ended_at - started_at)) / 60.0), 0) FROM ride",
            nativeQuery = true
    )
    double getAverageRideDurationMinutes();

    @Query(
            value = """
                    SELECT COALESCE(AVG(EXTRACT(EPOCH FROM (ended_at - started_at)) / 60.0), 0)
                    FROM ride
                    WHERE started_at >= :from
                      AND started_at < :to
                    """,
            nativeQuery = true
    )
    double getAverageRideDurationMinutes(@Param("from") Date from, @Param("to") Date to);

    @Query(
            value = """
                    SELECT COALESCE(MIN(EXTRACT(EPOCH FROM (ended_at - started_at)) / 60.0), 0)
                    FROM ride
                    WHERE started_at >= :from
                      AND started_at < :to
                    """,
            nativeQuery = true
    )
    double getShortestRideDurationMinutes(@Param("from") Date from, @Param("to") Date to);

    @Query(
            value = """
                    SELECT COALESCE(MAX(EXTRACT(EPOCH FROM (ended_at - started_at)) / 60.0), 0)
                    FROM ride
                    WHERE started_at >= :from
                      AND started_at < :to
                    """,
            nativeQuery = true
    )
    double getLongestRideDurationMinutes(@Param("from") Date from, @Param("to") Date to);

    @Query(
            value = """
                    SELECT COALESCE(AVG(EXTRACT(EPOCH FROM (ended_at - started_at)) / 60.0), 0)
                    FROM ride
                    WHERE bike_type = :bikeType
                      AND started_at >= :from
                      AND started_at < :to
                    """,
            nativeQuery = true
    )
    double getAverageRideDurationMinutesByBikeType(
            @Param("bikeType") String bikeType,
            @Param("from") Date from,
            @Param("to") Date to
    );

    @Query(
            value = """
                    SELECT COALESCE(AVG(EXTRACT(EPOCH FROM (ended_at - started_at)) / 60.0), 0)
                    FROM ride
                    WHERE user_type = :userType
                      AND started_at >= :from
                      AND started_at < :to
                    """,
            nativeQuery = true
    )
    double getAverageRideDurationMinutesByUserType(
            @Param("userType") String userType,
            @Param("from") Date from,
            @Param("to") Date to
    );

    @Query("""
            SELECT r.startStation.name
            FROM Ride r
            WHERE r.startStation IS NOT NULL
            GROUP BY r.startStation.name
            ORDER BY COUNT(r) DESC
            """)
    List<String> findMostUsedStartStationName(Pageable pageable);

    @Query("""
            SELECT r.endStation.name
            FROM Ride r
            WHERE r.endStation IS NOT NULL
            GROUP BY r.endStation.name
            ORDER BY COUNT(r) DESC
            """)
    List<String> findMostUsedEndStationName(Pageable pageable);

    @Query("""
            SELECT r.startStation.name, COUNT(r)
            FROM Ride r
            WHERE r.startStation IS NOT NULL
              AND r.startedAt >= :from
              AND r.startedAt < :to
            GROUP BY r.startStation.name
            ORDER BY COUNT(r) DESC
            """)
    List<Object[]> findTopStartStations(
            @Param("from") Date from,
            @Param("to") Date to,
            Pageable pageable
    );

    @Query("""
            SELECT r.endStation.name, COUNT(r)
            FROM Ride r
            WHERE r.endStation IS NOT NULL
              AND r.startedAt >= :from
              AND r.startedAt < :to
            GROUP BY r.endStation.name
            ORDER BY COUNT(r) DESC
            """)
    List<Object[]> findTopEndStations(
            @Param("from") Date from,
            @Param("to") Date to,
            Pageable pageable
    );

    @Query(
            value = """
                    SELECT station_name, SUM(ride_count) AS ride_count
                    FROM (
                        SELECT s.name AS station_name, COUNT(r.id) AS ride_count
                        FROM ride r
                        JOIN station s ON s.id = r.start_station_id
                        WHERE r.started_at >= :from
                          AND r.started_at < :to
                        GROUP BY s.name
                        UNION ALL
                        SELECT s.name AS station_name, COUNT(r.id) AS ride_count
                        FROM ride r
                        JOIN station s ON s.id = r.end_station_id
                        WHERE r.started_at >= :from
                          AND r.started_at < :to
                        GROUP BY s.name
                    ) station_usage
                    GROUP BY station_name
                    ORDER BY ride_count DESC
                    """,
            nativeQuery = true
    )
    List<Object[]> findBusiestStations(
            @Param("from") Date from,
            @Param("to") Date to,
            Pageable pageable
    );

    @Query("""
            SELECT r.startStation.name, r.endStation.name, COUNT(r)
            FROM Ride r
            WHERE r.startStation IS NOT NULL
              AND r.endStation IS NOT NULL
              AND r.startedAt >= :from
              AND r.startedAt < :to
            GROUP BY r.startStation.name, r.endStation.name
            ORDER BY COUNT(r) DESC
            """)
    List<Object[]> findTopRoutes(
            @Param("from") Date from,
            @Param("to") Date to,
            Pageable pageable
    );

    @Query("""
            SELECT r.startStation.name, r.endStation.name, COUNT(r)
            FROM Ride r
            WHERE r.startStation IS NOT NULL
              AND r.endStation IS NOT NULL
              AND r.userType = :userType
              AND r.startedAt >= :from
              AND r.startedAt < :to
            GROUP BY r.startStation.name, r.endStation.name
            ORDER BY COUNT(r) DESC
            """)
    List<Object[]> findTopRoutesByUserType(
            @Param("from") Date from,
            @Param("to") Date to,
            @Param("userType") UserType userType,
            Pageable pageable
    );

    @Query(
            value = """
                    SELECT CAST(started_at AS date) AS ride_date, COUNT(*) AS ride_count
                    FROM ride
                    WHERE started_at >= :from
                      AND started_at < :to
                    GROUP BY CAST(started_at AS date)
                    ORDER BY ride_date
                    """,
            nativeQuery = true
    )
    List<Object[]> findDailyRideCounts(@Param("from") Date from, @Param("to") Date to);

    @Query(
            value = """
                    SELECT CAST(started_at AS date) AS ride_date, COUNT(*) AS ride_count
                    FROM ride
                    WHERE started_at >= :from
                      AND started_at < :to
                    GROUP BY CAST(started_at AS date)
                    ORDER BY ride_count DESC, ride_date
                    """,
            nativeQuery = true
    )
    List<Object[]> findTopRideDays(
            @Param("from") Date from,
            @Param("to") Date to,
            Pageable pageable
    );

    @Query(
            value = """
                    SELECT CAST(EXTRACT(HOUR FROM started_at) AS integer) AS ride_hour, COUNT(*) AS ride_count
                    FROM ride
                    WHERE started_at >= :from
                      AND started_at < :to
                    GROUP BY ride_hour
                    ORDER BY ride_hour
                    """,
            nativeQuery = true
    )
    List<Object[]> findHourlyRideCounts(@Param("from") Date from, @Param("to") Date to);

    @Query(
            value = """
                    SELECT CAST(EXTRACT(ISODOW FROM started_at) AS integer) AS day_of_week, COUNT(*) AS ride_count
                    FROM ride
                    WHERE started_at >= :from
                      AND started_at < :to
                    GROUP BY day_of_week
                    ORDER BY day_of_week
                    """,
            nativeQuery = true
    )
    List<Object[]> findWeekdayRideCounts(@Param("from") Date from, @Param("to") Date to);

    @Query(
            value = """
                    SELECT
                        CASE
                            WHEN EXTRACT(ISODOW FROM started_at) IN (6, 7) THEN 'WEEKEND'
                            ELSE 'WEEKDAY'
                        END AS period_type,
                        COUNT(*) AS ride_count
                    FROM ride
                    WHERE started_at >= :from
                      AND started_at < :to
                    GROUP BY period_type
                    ORDER BY period_type
                    """,
            nativeQuery = true
    )
    List<Object[]> findWeekendRideCounts(@Param("from") Date from, @Param("to") Date to);

    @Query(
            value = """
                    SELECT
                        CAST(EXTRACT(ISODOW FROM started_at) AS integer) AS day_of_week,
                        CAST(EXTRACT(HOUR FROM started_at) AS integer) AS ride_hour,
                        COUNT(*) AS ride_count
                    FROM ride
                    WHERE started_at >= :from
                      AND started_at < :to
                    GROUP BY day_of_week, ride_hour
                    ORDER BY day_of_week, ride_hour
                    """,
            nativeQuery = true
    )
    List<Object[]> findRideHeatmap(@Param("from") Date from, @Param("to") Date to);

    @Query(
            value = """
                    SELECT
                        CAST(EXTRACT(HOUR FROM started_at) AS integer) AS ride_hour,
                        COALESCE(AVG(EXTRACT(EPOCH FROM (ended_at - started_at)) / 60.0), 0) AS average_duration
                    FROM ride
                    WHERE started_at >= :from
                      AND started_at < :to
                    GROUP BY ride_hour
                    ORDER BY ride_hour
                    """,
            nativeQuery = true
    )
    List<Object[]> findAverageDurationByHour(@Param("from") Date from, @Param("to") Date to);
}
