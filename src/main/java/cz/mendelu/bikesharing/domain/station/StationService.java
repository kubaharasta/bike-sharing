package cz.mendelu.bikesharing.domain.station;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class StationService {

    private final StationRepository stationRepository;

    public StationService(StationRepository stationRepository) {
        this.stationRepository = stationRepository;
    }

    public List<Station> getAllStations() {
        List<Station> stations = new ArrayList<>();
        stationRepository.findAll().forEach(stations::add);
        return stations;
    }

    public Optional<Station> getStation(Long id) {
        return stationRepository
                .findById(id);
    }

    public Station createStation(Station station) {
        return stationRepository.save(station);
    }

    public Station updateStation(Long id, Station station) {
        station.setId(id);
        return stationRepository.save(station);
    }

    public void deleteStation(Long id) {
        stationRepository.deleteById(id);
    }
}
