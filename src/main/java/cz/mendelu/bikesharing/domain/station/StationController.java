package cz.mendelu.bikesharing.domain.station;

import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import cz.mendelu.bikesharing.utils.response.ArrayResponse;
import cz.mendelu.bikesharing.utils.response.ObjectResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stations")
@Validated
public class StationController {

    private final StationService stationService;

    public StationController(StationService stationService) {
        this.stationService = stationService;
    }

    @GetMapping(value = "", produces = "application/json")
    @Valid
    public ArrayResponse<StationResponse> getAllStations() {
        return ArrayResponse.of(
                stationService.getAllStations(),
                StationResponse::new
        );
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Valid
    public ObjectResponse<StationResponse> getStationById(@PathVariable Long id) {
        Station station = stationService.
                getStation(id);
        if (station == null) {
            throw new NotFoundException();
        }
        return ObjectResponse.of(
                station,
                StationResponse::new
        );
    }

    @PostMapping(value = "", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Valid
    public ObjectResponse<StationResponse> createStation(@RequestBody @Valid StationRequest stationRequest) {
        Station station = new Station();
        stationRequest.toStation(station);

        station = stationService.createStation(station);

        return ObjectResponse.of(station, StationResponse::new);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Valid
    public ObjectResponse<StationResponse> updateStation(@PathVariable Long id, @RequestBody @Valid StationRequest stationRequest) {
        Station station = stationService.getStation(id);
        if (station == null) {
            throw new NotFoundException();
        }

        stationRequest.toStation(station);

        station = stationService.updateStation(id, station);

        return ObjectResponse.of(station, StationResponse::new);
    }

    @DeleteMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStation(@PathVariable Long id) {
        Station station = stationService.getStation(id);
        if (station == null) {
            throw new NotFoundException();
        }

        stationService.deleteStation(id);
    }
}
