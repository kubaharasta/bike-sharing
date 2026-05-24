package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.domain.station.StationService;
import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;

import java.util.Date;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class RideControllerUnitTest {

    @Test
    public void testGetAllRides_ReturnsServicePage() {
        // given
        RideService rideService = mock(RideService.class);
        PageRequest pageable = PageRequest.of(0, 20);
        Page<RideResponse> page = new PageImpl<>(List.of(new RideResponse(ride(1L))));
        when(rideService.getAllRides(pageable)).thenReturn(page);
        RideController controller = new RideController(rideService, mock(StationService.class));

        // when
        ResponseEntity<Page<RideResponse>> response = controller.getAllRides(pageable);

        // then
        assertThat(response.getBody(), equalTo(page));
    }

    @Test
    public void testGetRideById_WhenRideExistsReturnsResponse() {
        // given
        RideService rideService = mock(RideService.class);
        when(rideService.getRide(1L)).thenReturn(ride(1L));
        RideController controller = new RideController(rideService, mock(StationService.class));

        // when
        var response = controller.getRideById(1L);

        // then
        assertThat(response.getContent().getId(), equalTo(1L));
    }

    @Test
    public void testGetRideById_WhenMissingThrowsNotFound() {
        // given
        RideService rideService = mock(RideService.class);
        when(rideService.getRide(404L)).thenReturn(null);
        RideController controller = new RideController(rideService, mock(StationService.class));

        // when + then
        assertThrows(NotFoundException.class, () -> controller.getRideById(404L));
    }

    @Test
    public void testDeleteRide_WhenRideExistsDeletes() {
        // given
        RideService rideService = mock(RideService.class);
        when(rideService.getRide(1L)).thenReturn(ride(1L));
        RideController controller = new RideController(rideService, mock(StationService.class));

        // when
        controller.deleteRide(1L);

        // then
        verify(rideService).deleteRide(1L);
    }

    private Ride ride(Long id) {
        Ride ride = new Ride();
        ride.setId(id);
        ride.setExternalRideId("ride-" + id);
        ride.setBikeType(BikeType.CLASSIC_BIKE);
        ride.setUserType(UserType.MEMBER);
        ride.setStartedAt(new Date());
        ride.setEndedAt(new Date());
        return ride;
    }
}
