package cz.mendelu.bikesharing.domain.defect;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import cz.mendelu.bikesharing.utils.exceptions.ForbiddenException;
import cz.mendelu.bikesharing.domain.ride.Ride;
import cz.mendelu.bikesharing.domain.ride.RideService;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import cz.mendelu.bikesharing.utils.response.ArrayResponse;
import cz.mendelu.bikesharing.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/defects")
@Validated
@Tag(
        name = "Defects",
        description = "Management of bike-sharing defects"
)
public class DefectController {

    private final DefectService defectService;
    private final RideService rideService;

    public DefectController(DefectService defectService, RideService rideService) {
        this.defectService = defectService;
        this.rideService = rideService;
    }

    @GetMapping(value = "", produces = "application/json")
    @Operation(
            summary = "Get all defects",
            description = "Returns a list of all defects saved in the database."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of defects")
    })
    public ArrayResponse<DefectResponse> getAllDefects() {
        return ArrayResponse.of(
                defectService.getAllDefects(),
                DefectResponse::new
        );
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(
            summary = "Get defect by ID",
            description = "Returns a single defect by its ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Defect found"),
            @ApiResponse(responseCode = "404", description = "Defect not found")
    })
    public ObjectResponse<DefectResponse> getDefectById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Defect defect = defectService
                .getDefect(id)
                .orElseThrow(NotFoundException::new);
        checkOwnership(defect.getRide(), jwt);
        return ObjectResponse.of(
                defect,
                DefectResponse::new
        );
    }

    @PostMapping(value = "", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a station",
            description = "Creates a new defects and returns the created resource."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Station created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    public ObjectResponse<DefectResponse> createDefect(@RequestBody @Valid DefectRequest defectRequest, @AuthenticationPrincipal Jwt jwt) {
        Defect defect = new Defect();
        defectRequest.toDefect(defect, rideService);
        checkOwnership(defect.getRide(), jwt);

        defect = defectService.createDefect(defect);

        return ObjectResponse.of(
                defect,
                DefectResponse::new
        );
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(
            summary = "Fix defect",
            description = "Fixes a defect by marking it as fixed."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Defect fixed"),
            @ApiResponse(responseCode = "404", description = "Defect not found")
    })
    public ObjectResponse<DefectResponse> fixDefect(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Defect defect = defectService
                .getDefect(id)
                .orElseThrow(NotFoundException::new);
        checkOwnership(defect.getRide(), jwt);

        defectService.fixDefect(defect);
        return ObjectResponse.of(
                defect,
                DefectResponse::new
        );
    }

    @PatchMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(
            summary = "Update defect",
            description = "Updates the description of an existing defect."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Defect updated"),
            @ApiResponse(responseCode = "404", description = "Defect not found")
    })
    public ObjectResponse<DefectResponse> updateDefect(@PathVariable Long id, @RequestBody @Valid DefectRequest defectRequest, @AuthenticationPrincipal Jwt jwt) {
        Defect existing = defectService.getDefect(id).orElseThrow(NotFoundException::new);
        checkOwnership(existing.getRide(), jwt);
        Defect defect = defectService.updateDefect(id, defectRequest.getDescription());
        return ObjectResponse.of(
                defect,
                DefectResponse::new
        );
    }

    @DeleteMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete defect",
            description = "Deletes an existing defect by its ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Defect fixed"),
            @ApiResponse(responseCode = "404", description = "Defect not found")
    })
    public void deleteDefect(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Defect defect = defectService
                .getDefect(id)
                .orElseThrow(NotFoundException::new);
        checkOwnership(defect.getRide(), jwt);
        defectService.deleteDefect(id);
    }

    private void checkOwnership(Ride ride, Jwt jwt) {
        if (jwt == null) throw new ForbiddenException("Not authenticated");
        if (ride.getUser() == null || !ride.getUser().getKeycloakId().equals(jwt.getSubject())) {
            throw new ForbiddenException("Access denied. You can only access your own resources.");
        }
    }
}
