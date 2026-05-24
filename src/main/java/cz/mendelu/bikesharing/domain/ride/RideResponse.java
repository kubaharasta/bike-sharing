package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Date;

import cz.mendelu.bikesharing.domain.evaluation.EvaluationResponse;
import cz.mendelu.bikesharing.domain.defect.DefectResponse;
import java.util.List;
import java.util.stream.Collectors;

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
    private String startStationName;
    private Long endStationId;
    private String endStationName;
    private double startLat;
    private double startLng;
    private double endLat;
    private double endLng;
    private EvaluationResponse evaluation;
    private List<DefectResponse> defects;

    public RideResponse(Ride ride) {
        this.id = ride.getId();
        this.externalRideId = ride.getExternalRideId();
        this.bikeType = ride.getBikeType();
        this.startedAt = ride.getStartedAt();
        this.endedAt = ride.getEndedAt();
        this.userType = ride.getUserType();
        this.startStationId = ride.getStartStation() != null ? ride.getStartStation().getId() : null;
        this.startStationName = ride.getStartStation() != null ? ride.getStartStation().getName() : null;
        this.endStationId = ride.getEndStation() != null ? ride.getEndStation().getId() : null;
        this.endStationName = ride.getEndStation() != null ? ride.getEndStation().getName() : null;
        this.startLat = ride.getStartLat();
        this.startLng = ride.getStartLng();
        this.endLat = ride.getEndLat();
        this.endLng = ride.getEndLng();
        this.evaluation = ride.getEvaluation() != null ? new EvaluationResponse(ride.getEvaluation()) : null;
        this.defects = ride.getDefects() != null ? ride.getDefects().stream().map(DefectResponse::new).collect(Collectors.toList()) : null;

    }
}
