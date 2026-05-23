package cz.mendelu.bikesharing.utils;

import cz.mendelu.bikesharing.domain.ride.RideService;
import cz.mendelu.bikesharing.domain.station.StationService;
import cz.mendelu.bikesharing.utils.data.DataImporter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;
import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class DataImporterUnitTest {

    private RideService rideService;
    private StationService stationService;
    private ResourceLoader resourceLoader;
    private DataImporter dataImporter;

    @BeforeEach
    public void setup() {
        rideService = mock(RideService.class);
        stationService = mock(StationService.class);
        resourceLoader = mock(ResourceLoader.class);
        dataImporter = new DataImporter(rideService, stationService, resourceLoader);
        
        when(stationService.getAllStations()).thenReturn(Collections.emptyList());
    }

    @Test
    public void testParseRides() throws IOException {
        // given
        Resource resource = new FileSystemResource("src/test/resources/csv-data/test_rides.csv");

        // when
        int totalSaved = dataImporter.parseAndImportInBatches(resource);

        // then
        assertThat(totalSaved, equalTo(2));
        verify(rideService, times(1)).saveMany(any());
        verify(stationService, times(4)).createStation(any());
    }

    @Test
    public void testParseRides_EmptyFile() throws IOException {
        // given
        Resource resource = new FileSystemResource("src/test/resources/csv-data/empty.csv");

        // when
        int totalSaved = dataImporter.parseAndImportInBatches(resource);

        // then
        assertThat(totalSaved, equalTo(0));
        verify(rideService, never()).saveMany(any());
    }

    @Test
    public void testParseRides_InvalidRowSkipped() throws IOException {
        // given
        Resource resource = new FileSystemResource("src/test/resources/csv-data/invalid_row.csv");

        // when
        int totalSaved = dataImporter.parseAndImportInBatches(resource);

        // then
        assertThat(totalSaved, equalTo(1)); // Only valid row should be saved
    }

    @Test
    public void testParseRides_NonExistingFile() throws IOException {
        // given
        Resource resource = new FileSystemResource("src/test/resources/csv-data/non-existing.csv");

        // when
        int totalSaved = dataImporter.parseAndImportInBatches(resource);

        // then
        assertThat(totalSaved, equalTo(0));
        verify(rideService, never()).saveMany(any());

    }
}
