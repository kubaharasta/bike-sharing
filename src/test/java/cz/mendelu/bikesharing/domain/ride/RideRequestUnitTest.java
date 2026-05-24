package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.domain.station.Station;
import cz.mendelu.bikesharing.domain.station.StationService;
import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RideRequestUnitTest {

    @Test
    public void testToRideMapsFieldsAndStations() {
        Station startStation = station(1L, "Start");
        Station endStation = station(2L, "End");
        StationService stationService = mock(StationService.class);
        when(stationService.getStation(1L)).thenReturn(Optional.of(startStation));
        when(stationService.getStation(2L)).thenReturn(Optional.of(endStation));

        Date startedAt = new Date(1_000);
        Date endedAt = new Date(2_000);
        RideRequest request = new RideRequest(
                "RIDE-001",
                BikeType.ELECTRIC_BIKE,
                startedAt,
                endedAt,
                UserType.CASUAL,
                1L,
                2L,
                49.1,
                16.1,
                49.2,
                16.2
        );

        Ride ride = new Ride();
        request.toRide(ride, stationService);

        assertThat(ride.getExternalRideId(), is("RIDE-001"));
        assertThat(ride.getBikeType(), is(BikeType.ELECTRIC_BIKE));
        assertThat(ride.getStartedAt(), is(startedAt));
        assertThat(ride.getEndedAt(), is(endedAt));
        assertThat(ride.getUserType(), is(UserType.CASUAL));
        assertThat(ride.getStartStation(), is(startStation));
        assertThat(ride.getEndStation(), is(endStation));
        assertThat(ride.getStartLat(), is(49.1));
        assertThat(ride.getStartLng(), is(16.1));
        assertThat(ride.getEndLat(), is(49.2));
        assertThat(ride.getEndLng(), is(16.2));
    }

    @Test
    public void testToRideThrowsWhenStartStationIsMissing() {
        StationService stationService = mock(StationService.class);
        when(stationService.getStation(1L)).thenReturn(Optional.empty());

        RideRequest request = new RideRequest(
                "RIDE-001",
                BikeType.CLASSIC_BIKE,
                new Date(),
                new Date(),
                UserType.MEMBER,
                1L,
                2L,
                0,
                0,
                0,
                0
        );

        assertThrows(NotFoundException.class, () -> request.toRide(new Ride(), stationService));
    }

    private Station station(Long id, String name) {
        Station station = new Station();
        station.setId(id);
        station.setName(name);
        station.setExternalStationId("station-" + id);
        return station;
    }
}
