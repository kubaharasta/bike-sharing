package cz.mendelu.bikesharing.domain.defect;

import cz.mendelu.bikesharing.domain.ride.Ride;
import cz.mendelu.bikesharing.domain.ride.RideService;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DefectRequestUnitTest {

    @Test
    public void testToDefectMapsRideAndDescriptionAndStartsUnfixed() {
        Ride ride = new Ride();
        ride.setId(1L);
        RideService rideService = mock(RideService.class);
        when(rideService.getRide(1L)).thenReturn(ride);

        Defect defect = new Defect();
        defect.setFixed(true);
        new DefectRequest(1L, "Flat tire").toDefect(defect, rideService);

        assertThat(defect.getRide(), is(ride));
        assertThat(defect.getDescription(), is("Flat tire"));
        assertThat(defect.isFixed(), is(false));
    }

    @Test
    public void testToDefectThrowsWhenRideIsMissing() {
        RideService rideService = mock(RideService.class);
        when(rideService.getRide(1L)).thenReturn(null);

        DefectRequest request = new DefectRequest(1L, "Flat tire");

        assertThrows(NotFoundException.class, () -> request.toDefect(new Defect(), rideService));
    }
}
