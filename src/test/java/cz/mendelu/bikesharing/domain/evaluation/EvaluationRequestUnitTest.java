package cz.mendelu.bikesharing.domain.evaluation;

import cz.mendelu.bikesharing.domain.ride.Ride;
import cz.mendelu.bikesharing.domain.ride.RideService;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class EvaluationRequestUnitTest {

    @Test
    public void testToEvaluationMapsRideRatingAndDescription() {
        Ride ride = new Ride();
        ride.setId(1L);
        RideService rideService = mock(RideService.class);
        when(rideService.getRide(1L)).thenReturn(ride);

        Evaluation evaluation = new Evaluation();
        new EvaluationRequest(1L, 5, "Great ride").toEvaluation(evaluation, rideService);

        assertThat(evaluation.getRide(), is(ride));
        assertThat(evaluation.getRating(), is(5));
        assertThat(evaluation.getDescription(), is("Great ride"));
    }

    @Test
    public void testToEvaluationThrowsWhenRideIsMissing() {
        RideService rideService = mock(RideService.class);
        when(rideService.getRide(1L)).thenReturn(null);

        EvaluationRequest request = new EvaluationRequest(1L, 5, "Great ride");

        assertThrows(NotFoundException.class, () -> request.toEvaluation(new Evaluation(), rideService));
    }
}
