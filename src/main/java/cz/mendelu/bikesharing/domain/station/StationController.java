package cz.mendelu.bikesharing.domain.station;

import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import cz.mendelu.bikesharing.utils.response.ArrayResponse;
import cz.mendelu.bikesharing.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cz.mendelu.bikesharing.config.OpenApiConfig.OAUTH_SCHEME_NAME;

@RestController
@RequestMapping("/stations")
@Validated
@Tag(
        name = "Stations",
        description = "Management of bike-sharing stations"
)
public class StationController {

    private final StationService stationService;

    public StationController(StationService stationService) {
        this.stationService = stationService;
    }

    @GetMapping(value = "", produces = "application/json")
    @Valid
    @Operation(
            summary = "Get all stations",
            description = "Returns a list of all stations saved in the database."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of stations")
    })
    public ArrayResponse<StationResponse> getAllStations() {
        return ArrayResponse.of(
                stationService.getAllStations(),
                StationResponse::new
        );
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Valid
    @Operation(
            summary = "Get station by ID",
            description = "Returns a single station by its ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Station found"),
            @ApiResponse(responseCode = "404", description = "Station not found")
    })
    public ObjectResponse<StationResponse> getStationById(@PathVariable Long id) {
        Station station = stationService.
                getStation(id)
                .orElseThrow(NotFoundException::new);
        return ObjectResponse.of(
                station,
                StationResponse::new
        );
    }

    @PostMapping(value = "", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Valid
    @Operation(
            summary = "Create a station",
            description = "Creates a new bike-sharing station and returns the created resource.",
            security = @SecurityRequirement(name = OAUTH_SCHEME_NAME)
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Station created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    public ObjectResponse<StationResponse> createStation(@RequestBody @Valid StationRequest stationRequest) {
        Station station = new Station();
        stationRequest.toStation(station);

        station = stationService.createStation(station);

        return ObjectResponse.of(station, StationResponse::new);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Valid
    @Operation(
            summary = "Update a station",
            description = "Updates an existing station by its ID and returns the updated resource.",
            security = @SecurityRequirement(name = OAUTH_SCHEME_NAME)
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Station updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Station not found")
    })
    public ObjectResponse<StationResponse> updateStation(@PathVariable Long id, @RequestBody @Valid StationRequest stationRequest) {
        Station station = stationService
                .getStation(id)
                .orElseThrow(NotFoundException::new);

        stationRequest.toStation(station);

        station = stationService.updateStation(id, station);

        return ObjectResponse.of(station, StationResponse::new);
    }

    @DeleteMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a station",
            description = "Deletes an existing station by its ID.",
            security = @SecurityRequirement(name = OAUTH_SCHEME_NAME)
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Station deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Station not found")
    })
    public void deleteStation(@PathVariable Long id) {
        stationService
                .getStation(id)
                .orElseThrow(NotFoundException::new);
        stationService.deleteStation(id);
    }
}
