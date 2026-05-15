package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Date;

@Data
public class RideResponse {

    @NotNull
    private Long id;

    private String externalRideId;
    private BikeType bikeType;
    private Date startedAt;
    private Date endedAt;
    private UserType userType;
    private Long startStationId;
    private Long endStationId;
    private double startLat;
    private double startLng;
    private double endLat;
    private double endLng;

    public RideResponse(Ride ride) {
        this.id = ride.getId();
        this.externalRideId = ride.getExternalRideId();
        this.bikeType = ride.getBikeType();
        this.startedAt = ride.getStartedAt();
        this.endedAt = ride.getEndedAt();
        this.userType = ride.getUserType();
        this.startStationId = ride.getStartStation() != null ? ride.getStartStation().getId() : null;
        this.endStationId = ride.getEndStation() != null ? ride.getEndStation().getId() : null;
        this.startLat = ride.getStartLat();
        this.startLng = ride.getStartLng();
        this.endLat = ride.getEndLat();
        this.endLng = ride.getEndLng();

    }
}
