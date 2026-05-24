package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.domain.station.StationService;
import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;

import org.springframework.security.oauth2.jwt.Jwt;
import cz.mendelu.bikesharing.domain.user.BikeUser;
import java.util.UUID;
import cz.mendelu.bikesharing.domain.user.BikeUserService;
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

    private Jwt mockJwt() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("user-123");
        return jwt;
    }

    @Test
    public void testGetAllRides_ReturnsServicePage() {
        // given
        RideService rideService = mock(RideService.class);
        PageRequest pageable = PageRequest.of(0, 20);
        Page<RideResponse> page = new PageImpl<>(List.of(new RideResponse(ride(1L))));
        when(rideService.getAllRides(pageable)).thenReturn(page);
        RideController controller = new RideController(rideService, mock(StationService.class), mock(BikeUserService.class));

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
        RideController controller = new RideController(rideService, mock(StationService.class), mock(BikeUserService.class));

        // when
        var response = controller.getRideById(1L, mockJwt());

        // then
        assertThat(response.getContent().getId(), equalTo(1L));
    }

    @Test
    public void testGetRideById_WhenMissingThrowsNotFound() {
        // given
        RideService rideService = mock(RideService.class);
        when(rideService.getRide(404L)).thenReturn(null);
        RideController controller = new RideController(rideService, mock(StationService.class), mock(BikeUserService.class));

        // when + then
        assertThrows(NotFoundException.class, () -> controller.getRideById(404L, mockJwt()));
    }

    @Test
    public void testDeleteRide_WhenRideExistsDeletes() {
        // given
        RideService rideService = mock(RideService.class);
        when(rideService.getRide(1L)).thenReturn(ride(1L));
        RideController controller = new RideController(rideService, mock(StationService.class), mock(BikeUserService.class));

        // when
        controller.deleteRide(1L, mockJwt());

        // then
        verify(rideService).deleteRide(1L);
    }

    private Ride ride(Long id) {
        BikeUser user = new BikeUser(); user.setKeycloakId("user-123"); Ride ride = new Ride(); ride.setId(id); ride.setUser(user);
        ride.setExternalRideId("ride-" + id);
        ride.setBikeType(BikeType.CLASSIC_BIKE);
        ride.setUserType(UserType.MEMBER);
        ride.setStartedAt(new Date());
        ride.setEndedAt(new Date());
        return ride;
    }
}
