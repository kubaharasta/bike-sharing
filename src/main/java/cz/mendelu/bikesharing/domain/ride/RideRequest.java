package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.domain.station.Station;
import cz.mendelu.bikesharing.domain.station.StationService;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RideRequest {

    @NotNull
    @NotEmpty
    private String externalRideId;

    @NotNull
    private BikeType bikeType;

    @NotNull
    private Date startedAt;

    @NotNull
    private Date endedAt;

    @NotNull
    private UserType userType;

    private Long startStationId;
    private Long endStationId;

    private double startLat;
    private double startLng;
    private double endLat;
    private double endLng;

    public void toRide(Ride ride, StationService stationService) {
        ride.setExternalRideId(externalRideId);
        ride.setBikeType(bikeType);
        ride.setStartedAt(startedAt);
        ride.setEndedAt(endedAt);
        ride.setUserType(userType);
        ride.setStartLat(startLat);
        ride.setStartLng(startLng);
        ride.setEndLat(endLat);
        ride.setEndLng(endLng);

        Station startStation = stationService
                .getStation(startStationId)
                .orElseThrow(NotFoundException::new);
        Station endStation = stationService
                .getStation(endStationId)
                .orElseThrow(NotFoundException::new);
        ride.setStartStation(startStation);
        ride.setEndStation(endStation);
    }
}
