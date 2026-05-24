package cz.mendelu.bikesharing.domain.station;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class StationServiceUnitTest {

    @Test
    public void testGetAllStationsReturnsRepositoryContent() {
        Station first = station(1L, "100", "Main");
        Station second = station(2L, "101", "Square");
        StationRepository repository = mock(StationRepository.class);
        when(repository.findAll()).thenReturn(List.of(first, second));

        StationService service = new StationService(repository);

        assertThat(service.getAllStations(), contains(first, second));
    }

    @Test
    public void testGetStationReturnsOptionalFromRepository() {
        Station station = station(1L, "100", "Main");
        StationRepository repository = mock(StationRepository.class);
        when(repository.findById(1L)).thenReturn(Optional.of(station));

        StationService service = new StationService(repository);

        assertThat(service.getStation(1L), is(Optional.of(station)));
    }

    @Test
    public void testCreateStationDelegatesToRepository() {
        Station station = station(null, "100", "Main");
        StationRepository repository = mock(StationRepository.class);
        when(repository.save(station)).thenReturn(station);

        StationService service = new StationService(repository);

        assertThat(service.createStation(station), is(station));
        verify(repository).save(station);
    }

    @Test
    public void testUpdateStationSetsIdBeforeSaving() {
        Station station = station(null, "100", "Updated");
        StationRepository repository = mock(StationRepository.class);
        StationService service = new StationService(repository);

        service.updateStation(5L, station);

        verify(repository).save(argThat(savedStation ->
                savedStation.getId().equals(5L)
                        && savedStation.getName().equals("Updated")
        ));
    }

    @Test
    public void testDeleteStationDelegatesToRepository() {
        StationRepository repository = mock(StationRepository.class);
        StationService service = new StationService(repository);

        service.deleteStation(1L);

        verify(repository).deleteById(1L);
    }

    private Station station(Long id, String externalStationId, String name) {
        Station station = new Station();
        station.setId(id);
        station.setExternalStationId(externalStationId);
        station.setName(name);
        return station;
    }
}
