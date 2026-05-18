package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RideRepository extends JpaRepository<Ride, Long> {

    long countByBikeType(BikeType bikeType);

    long countByUserType(UserType userType);

    @Query(
            value = "SELECT COALESCE(AVG(EXTRACT(EPOCH FROM (ended_at - started_at)) / 60.0), 0) FROM ride",
            nativeQuery = true
    )
    double getAverageRideDurationMinutes();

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
}
