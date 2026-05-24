package cz.mendelu.bikesharing.domain.ride;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class RideService {

    private final RideRepository rideRepository;

    public RideService(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    public Page<RideResponse> getAllRides(Pageable pageable) {
        return rideRepository.findAll(pageable)
                .map(this::convertToResponse);
    }

    public List<RideResponse> getMyRides(String keycloakId) {
        return rideRepository.findByUser_KeycloakIdOrderByStartedAtDesc(keycloakId)
                .stream()
                .map(this::convertToResponse)
                .toList();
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


    private RideResponse convertToResponse(Ride ride) {
        return new RideResponse(ride);
    }

    public long countRides() {
        return rideRepository.count();
    }
}