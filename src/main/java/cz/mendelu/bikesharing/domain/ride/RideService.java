package cz.mendelu.bikesharing.domain.ride;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RideService {

    private final RideRepository rideRepository;

    public RideService(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    public List<Ride> getAllRides() {
        List<Ride> rides = new ArrayList<>();
        rideRepository.findAll().forEach(rides::add);
        return rides;
    }

    public Ride getRide(Long id) {
        return rideRepository
                .findById(id)
                .orElse(null);
    }

    public Ride createRide(Ride ride) {
        return rideRepository.save(ride);
    }

    public Ride updateRide(Long id, Ride ride) {
        ride.setId(id);
        return rideRepository.save(ride);
    }

    public void deleteRide(Long id) {
        rideRepository.deleteById(id);
    }

    @Transactional
    public void saveMany(List<Ride> rides) {
        rideRepository.saveAll(rides);
    }
}
