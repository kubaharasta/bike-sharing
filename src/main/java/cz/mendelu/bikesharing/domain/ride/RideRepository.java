package cz.mendelu.bikesharing.domain.ride;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RideRepository extends JpaRepository<Ride, Long> {

    @Override
    @EntityGraph(attributePaths = {"startStation", "endStation"})
    List<Ride> findAll();
}
