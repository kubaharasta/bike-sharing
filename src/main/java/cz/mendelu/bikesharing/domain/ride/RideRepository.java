package cz.mendelu.bikesharing.domain.ride;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;

public interface RideRepository extends JpaRepository<Ride, Long> {

    @Override
    @EntityGraph(attributePaths = {"startStation", "endStation"})
    List<Ride> findAll();

    @EntityGraph(attributePaths = {"startStation", "endStation", "user"})
    List<Ride> findByStartedAtGreaterThanEqualAndStartedAtLessThan(Date from, Date to);

    @EntityGraph(attributePaths = {"startStation", "endStation", "user"})
    List<Ride> findTop5000ByStartedAtGreaterThanEqualAndStartedAtLessThanOrderByStartedAtDesc(Date from, Date to);

    @EntityGraph(attributePaths = {"startStation", "endStation", "evaluation", "defects"})
    List<Ride> findByUser_KeycloakIdOrderByStartedAtDesc(String keycloakId);
}
