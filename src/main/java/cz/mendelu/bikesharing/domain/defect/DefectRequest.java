package cz.mendelu.bikesharing.domain.defect;

import cz.mendelu.bikesharing.domain.ride.Ride;
import cz.mendelu.bikesharing.domain.ride.RideService;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DefectRequest {

    @NotEmpty
    private Long rideId;

    @NotEmpty
    private String description;

    public void toDefect(Defect defect, RideService rideService) {
        Ride ride = rideService.getRide(rideId);
        if (ride == null) { throw new NotFoundException();}
        defect.setRide(ride);
        defect.setDescription(description);
        defect.setFixed(false);
    }
}
