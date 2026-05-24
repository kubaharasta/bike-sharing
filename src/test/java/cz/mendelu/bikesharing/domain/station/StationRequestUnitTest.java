package cz.mendelu.bikesharing.domain.station;

import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class StationRequestUnitTest {

    @Test
    public void testToStationMapsNameAndExternalStationId() {
        Station station = new Station();
        StationRequest request = new StationRequest("Main station", "100");

        request.toStation(station);

        assertThat(station.getName(), is("Main station"));
        assertThat(station.getExternalStationId(), is("100"));
    }

    @Test
    public void testToStationKeepsExistingExternalStationIdWhenRequestValueIsNull() {
        Station station = new Station();
        station.setExternalStationId("existing");
        StationRequest request = new StationRequest("Updated station", null);

        request.toStation(station);

        assertThat(station.getName(), is("Updated station"));
        assertThat(station.getExternalStationId(), is("existing"));
    }
}
