package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.domain.station.StationService;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import cz.mendelu.bikesharing.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cz.mendelu.bikesharing.config.OpenApiConfig.OAUTH_SCHEME_NAME;

@RestController
@RequestMapping("/rides")
@Validated
@Tag(
        name = "Rides",
        description = "Management of bike-sharing rides"
)
public class RideController {

    public RideService rideService;
    public StationService stationService;

    public RideController(RideService rideService, StationService stationService) {
        this.rideService = rideService;
        this.stationService = stationService;
    }

    @GetMapping(value = "", produces = "application/json")
    @Operation(
            summary = "Get all rides",
            description = "Returns a list of all rides saved in the database."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of rides")
    })
    public ResponseEntity<Page<RideResponse>> getAllRides(
            @ParameterObject @PageableDefault(size = 20, sort = "startedAt") Pageable pageable) {

        return ResponseEntity.ok(rideService.getAllRides(pageable));
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(
            summary = "Get ride by ID",
            description = "Returns a single ride by its ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ride found"),
            @ApiResponse(responseCode = "404", description = "Ride not found")
    })
    public ObjectResponse<RideResponse> getRideById(@PathVariable Long id) {
        Ride ride = rideService.getRide(id);
        if (ride == null) {
            throw new NotFoundException();
        }
        return ObjectResponse.of(
                ride,
                RideResponse::new
        );
    }

    @PostMapping(value = "", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Valid
    @Operation(
            summary = "Create a ride",
            description = "Creates a new ride and returns the created resource.",
            security = @SecurityRequirement(name = OAUTH_SCHEME_NAME)
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ride created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    public ObjectResponse<RideResponse> createRide(@RequestBody @Valid RideRequest rideRequest) {
        Ride ride = new Ride();
        rideRequest.toRide(ride, stationService);
        ride = rideService.createRide(ride);
        return ObjectResponse.of(ride, RideResponse::new);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Valid
    @Operation(
            summary = "Update a ride",
            description = "Updates an existing ride by its ID and returns the updated resource.",
            security = @SecurityRequirement(name = OAUTH_SCHEME_NAME)
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Ride updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Ride not found")
    })
    public ObjectResponse<RideResponse> updateRide(@PathVariable Long id, @RequestBody @Valid RideRequest rideRequest) {
        Ride ride = rideService.getRide(id);
        if (ride == null) {
            throw new NotFoundException();
        }

        rideRequest.toRide(ride, stationService);
        ride = rideService.updateRide(id, ride);
        return ObjectResponse.of(ride, RideResponse::new);
    }

    @DeleteMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a ride",
            description = "Deletes an existing ride by its ID.",
            security = @SecurityRequirement(name = OAUTH_SCHEME_NAME)
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ride deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Ride not found")
    })
    public void deleteRide(@PathVariable Long id) {
        Ride ride = rideService.getRide(id);
        if (ride == null) {
            throw new NotFoundException();
        }
        rideService.deleteRide(id);
    }
}
