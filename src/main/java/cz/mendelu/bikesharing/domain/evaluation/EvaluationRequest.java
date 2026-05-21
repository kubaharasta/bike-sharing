package cz.mendelu.bikesharing.domain.evaluation;

import cz.mendelu.bikesharing.domain.ride.Ride;
import cz.mendelu.bikesharing.domain.ride.RideService;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EvaluationRequest {

    @NotNull
    private Long rideId;

    @NotNull
    private int rating;

    private String description;

    public void toEvaluation(Evaluation evaluation, RideService rideService) {
        evaluation.setRating(rating);
        evaluation.setDescription(description);

        Ride ride = rideService.getRide(rideId);
        if (ride == null) { throw new NotFoundException();}
        evaluation.setRide(ride);
    }
}
