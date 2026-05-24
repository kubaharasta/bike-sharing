package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RideServiceUnitTest {

    @Test
    public void testGetAllRidesMapsPageToResponse() {
        Ride ride = ride(1L, "RIDE-001");
        var pageable = PageRequest.of(0, 20);

        RideRepository repository = mock(RideRepository.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(ride)));

        RideService service = new RideService(repository);

        var result = service.getAllRides(pageable);

        assertThat(result.getTotalElements(), is(1L));
        assertThat(result.getContent().get(0).getId(), is(1L));
        assertThat(result.getContent().get(0).getExternalRideId(), is("RIDE-001"));
        assertThat(result.getContent().get(0).getBikeType(), is(BikeType.CLASSIC_BIKE));
    }

    @Test
    public void testGetRideReturnsRideWhenFound() {
        Ride ride = ride(1L, "RIDE-001");
        RideRepository repository = mock(RideRepository.class);
        when(repository.findById(1L)).thenReturn(Optional.of(ride));

        RideService service = new RideService(repository);

        assertThat(service.getRide(1L), is(ride));
    }

    @Test
    public void testGetRideReturnsNullWhenMissing() {
        RideRepository repository = mock(RideRepository.class);
        when(repository.findById(404L)).thenReturn(Optional.empty());

        RideService service = new RideService(repository);

        assertThat(service.getRide(404L), nullValue());
    }

    @Test
    public void testUpdateRideSetsIdBeforeSaving() {
        RideRepository repository = mock(RideRepository.class);
        RideService service = new RideService(repository);
        Ride ride = ride(null, "RIDE-UPDATED");

        service.updateRide(10L, ride);

        verify(repository).save(argThat(savedRide ->
                savedRide.getId().equals(10L)
                        && savedRide.getExternalRideId().equals("RIDE-UPDATED")
        ));
    }

    @Test
    public void testSaveManyDelegatesToRepository() {
        RideRepository repository = mock(RideRepository.class);
        RideService service = new RideService(repository);
        List<Ride> rides = List.of(ride(1L, "RIDE-001"), ride(2L, "RIDE-002"));

        service.saveMany(rides);

        verify(repository).saveAll(rides);
    }

    @Test
    public void testDeleteRideDelegatesToRepository() {
        RideRepository repository = mock(RideRepository.class);
        RideService service = new RideService(repository);

        service.deleteRide(1L);

        verify(repository).deleteById(1L);
    }

    private Ride ride(Long id, String externalRideId) {
        Ride ride = new Ride();
        ride.setId(id);
        ride.setExternalRideId(externalRideId);
        ride.setBikeType(BikeType.CLASSIC_BIKE);
        ride.setStartedAt(new Date(1_000));
        ride.setEndedAt(new Date(2_000));
        ride.setUserType(UserType.MEMBER);
        return ride;
    }
}
