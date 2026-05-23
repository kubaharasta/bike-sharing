package cz.mendelu.bikesharing.utils.data;

import com.opencsv.CSVReader;
import cz.mendelu.bikesharing.domain.ride.Ride;
import cz.mendelu.bikesharing.domain.ride.RideService;
import cz.mendelu.bikesharing.domain.station.Station;
import cz.mendelu.bikesharing.domain.station.StationService;
import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Profile;

import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Slf4j
@Profile("!test")
public class DataImporter {

    private final RideService rideService;
    private final StationService stationService;
    private final ResourceLoader resourceLoader;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");

    private static final int BATCH_SIZE = 5000;

    public DataImporter(RideService rideService,
                        StationService stationService,
                        ResourceLoader resourceLoader) {
        this.rideService = rideService;
        this.stationService = stationService;
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    public void importRides() {
        long startTime = System.currentTimeMillis();
        log.info("Checking database for existing ride data...");

        if (rideService.countRides() > 0) {
            log.info("Database already contains data. CSV import skipped.");
            return;
        }

        log.info("Database is empty. Starting import of CSV file...");

        Resource resource = resourceLoader.getResource("classpath:data/rides.csv");

        int totalSaved = parseAndImportInBatches(resource);

        long duration = System.currentTimeMillis() - startTime;
        log.info("Import finished! Total saved rides: {} in {} ms", totalSaved, duration);
    }

    public int parseAndImportInBatches(Resource resource) {
        List<Ride> batchList = new ArrayList<>(BATCH_SIZE);
        int totalCounter = 0;

        Map<String, Station> stationCache = new HashMap<>();
        try {
            for (Station s : stationService.getAllStations()) {
                stationCache.put(s.getExternalStationId(), s);
            }
            log.info("Pre-loaded {} stations into cache.", stationCache.size());
        } catch (Exception e) {
            log.warn("Could not pre-load stations, cache will start empty.", e);
        }

        try (CSVReader reader = new CSVReader(new InputStreamReader(resource.getInputStream()))) {
            // skip the header row
            reader.skip(1);

            // read row by row
            String[] nextLine;

            while ((nextLine = reader.readNext()) != null) {

                if (nextLine.length < 13) continue;

                String externalRideId = nextLine[0];
                String bikeTypeStr = nextLine[1];
                String startedAtStr = nextLine[2];
                String endedAtStr = nextLine[3];
                String startStationName = nextLine[4];
                String startStationIdStr = nextLine[5];
                String endStationName = nextLine[6];
                String endStationIdStr = nextLine[7];
                String startLatStr = nextLine[8];
                String startLngStr = nextLine[9];
                String endLatStr = nextLine[10];
                String endLngStr = nextLine[11];
                String userTypeStr = nextLine[12];

                if (externalRideId.isEmpty() || startedAtStr.isEmpty() || endedAtStr.isEmpty()) {
                    continue;
                }

                Ride ride = new Ride();
                ride.setExternalRideId(externalRideId);

                // parse enums
                try {
                    ride.setBikeType(BikeType.valueOf(bikeTypeStr.toUpperCase()));
                    ride.setUserType(UserType.valueOf(userTypeStr.toUpperCase()));
                    ride.setStartedAt(dateFormat.parse(startedAtStr));
                    ride.setEndedAt(dateFormat.parse(endedAtStr));
                } catch (Exception e) {
                    log.warn("Row skipped due to parsing error: {}", externalRideId);
                    continue;
                }

                // parse coordinates
                ride.setStartLat(startLatStr.isEmpty() ? 0.0 : Double.parseDouble(startLatStr));
                ride.setStartLng(startLngStr.isEmpty() ? 0.0 : Double.parseDouble(startLngStr));
                ride.setEndLat(endLatStr.isEmpty() ? 0.0 : Double.parseDouble(endLatStr));
                ride.setEndLng(endLngStr.isEmpty() ? 0.0 : Double.parseDouble(endLngStr));

                // start station
                if (!startStationIdStr.isEmpty()) {
                    Station startStation = getOrCreateStationFromCache(startStationIdStr, startStationName, stationCache);
                    ride.setStartStation(startStation);
                }
                if (!endStationIdStr.isEmpty()) {
                    Station endStation = getOrCreateStationFromCache(endStationIdStr, endStationName, stationCache);
                    ride.setEndStation(endStation);
                }

                batchList.add(ride);

                if (batchList.size() >= BATCH_SIZE) {
                    rideService.saveMany(batchList);
                    totalCounter += batchList.size();
                    log.info("Progress: Saved {} rides...", totalCounter);
                    batchList.clear();
                }
            }

            // Save any remainder that did not reach the full BATCH_SIZE
            if (!batchList.isEmpty()) {
                rideService.saveMany(batchList);
                totalCounter += batchList.size();
                batchList.clear();
            }

        } catch (Exception e) {
            log.error("Error during batch parsing of rides CSV: ", e);
        }
        return totalCounter;
    }

    /**
     * First search for the station in local memory (Map) using externalId.
     * If not found, create a new one and save to the Map.
     */
    private Station getOrCreateStationFromCache(String externalId, String name, Map<String, Station> stationCache) {
        Station station = stationCache.get(externalId);
        if (station == null) {
            Station newStation = new Station();
            newStation.setExternalStationId(externalId);
            newStation.setName(name.isEmpty() ? "Unknown Station" : name);

            station = stationService.createStation(newStation);
            stationCache.put(externalId, station);
        }
        return station;
    }
}
