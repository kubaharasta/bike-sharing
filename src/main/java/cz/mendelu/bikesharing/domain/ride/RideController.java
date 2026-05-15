package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.domain.station.StationService;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import cz.mendelu.bikesharing.utils.response.ArrayResponse;
import cz.mendelu.bikesharing.utils.response.ObjectResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rides")
@Validated
public class RideController {

    public RideService rideService;
    public StationService stationService;

    public RideController(RideService rideService, StationService stationService) {
        this.rideService = rideService;
        this.stationService = stationService;
    }

    @GetMapping(value = "", produces = "application/json")
    public ArrayResponse<RideResponse> getAllRides() {
        return ArrayResponse.of(
                rideService.getAllRides(),
                RideResponse::new
        );
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    public ObjectResponse<RideResponse> getRideById(@PathVariable Long id) {
        Ride ride = rideService.getRide(id);
        if (ride == null) {
            throw new NotFoundException();
        }
        return ObjectResponse.of(
                ride,
                RideResponse::new
        );
    }

    @PostMapping(value = "", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Valid
    public ObjectResponse<RideResponse> createRide(@RequestBody @Valid RideRequest rideRequest) {
        Ride ride = new Ride();
        rideRequest.toRide(ride, stationService);
        ride = rideService.createRide(ride);
        return ObjectResponse.of(ride, RideResponse::new);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Valid
    public ObjectResponse<RideResponse> updateRide(@PathVariable Long id, @RequestBody @Valid RideRequest rideRequest) {
        Ride ride = rideService.getRide(id);
        if (ride == null) {
            throw new NotFoundException();
        }

        rideRequest.toRide(ride, stationService);
        ride = rideService.updateRide(id, ride);
        return ObjectResponse.of(ride, RideResponse::new);
    }

    @DeleteMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRide(@PathVariable Long id) {
        Ride ride = rideService.getRide(id);
        if (ride == null) {
            throw new NotFoundException();
        }
        rideService.deleteRide(id);
    }
}
