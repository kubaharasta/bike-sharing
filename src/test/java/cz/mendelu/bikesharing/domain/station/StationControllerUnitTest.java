package cz.mendelu.bikesharing.domain.station;

import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class StationControllerUnitTest {

    @Test
    public void testGetAllStations_ReturnsMappedStations() {
        // given
        StationService stationService = mock(StationService.class);
        when(stationService.getAllStations()).thenReturn(List.of(station(1L)));
        StationController controller = new StationController(stationService);

        // when
        var response = controller.getAllStations();

        // then
        assertThat(response.getCount(), equalTo(1));
        assertThat(response.getItems().get(0).getId(), equalTo(1L));
    }

    @Test
    public void testGetStationById_WhenMissingThrowsNotFound() {
        // given
        StationService stationService = mock(StationService.class);
        when(stationService.getStation(404L)).thenReturn(Optional.empty());
        StationController controller = new StationController(stationService);

        // when + then
        assertThrows(NotFoundException.class, () -> controller.getStationById(404L));
    }

    @Test
    public void testDeleteStation_WhenStationExistsDeletes() {
        // given
        StationService stationService = mock(StationService.class);
        when(stationService.getStation(1L)).thenReturn(Optional.of(station(1L)));
        StationController controller = new StationController(stationService);

        // when
        controller.deleteStation(1L);

        // then
        verify(stationService).deleteStation(1L);
    }

    private Station station(Long id) {
        Station station = new Station();
        station.setId(id);
        station.setExternalStationId("station-" + id);
        station.setName("Station " + id);
        return station;
    }
}
