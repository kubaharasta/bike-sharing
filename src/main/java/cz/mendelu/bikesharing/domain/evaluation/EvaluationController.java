package cz.mendelu.bikesharing.domain.evaluation;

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
@RequestMapping("/evaluation")
@Validated
@Tag(
        name = "Evaluation",
        description = "Management of rides' evaluations"
)
public class EvaluationController {

    private final EvaluationService evaluationService;
    private final RideService rideService;

    public EvaluationController(EvaluationService evaluationService, RideService rideService) {
        this.evaluationService = evaluationService;
        this.rideService = rideService;
    }

    @GetMapping(value = "", produces = "application/json")
    @Operation(
            summary = "Get all evaluations",
            description = "Returns a list of all evaluations saved in the database."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of evaluations")
    })
    public ArrayResponse<EvaluationResponse> getAllEvaluations() {
        return ArrayResponse.of(
                evaluationService.getAllEvaluations(),
                EvaluationResponse::new
        );
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(
            summary = "Get evaluation by ID",
            description = "Returns a single evaluation by its ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Evaluation found"),
            @ApiResponse(responseCode = "404", description = "Evaluation not found")
    })
    public ObjectResponse<EvaluationResponse> getEvaluationById(@PathVariable Long id) {
        Evaluation evaluation = evaluationService
                .getEvaluation(id)
                .orElseThrow(NotFoundException::new);
        return ObjectResponse.of(
                evaluation,
                EvaluationResponse::new
        );
    }

    @PostMapping(value = "", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create an evaluation",
            description = "Creates a new evaluation and returns the created resource."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Evaluation created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    public ObjectResponse<EvaluationResponse> createEvaluation(@RequestBody @Valid EvaluationRequest evaluationRequest) {
        Evaluation evaluation = new Evaluation();
        evaluationRequest.toEvaluation(evaluation, rideService);

        evaluation = evaluationService.createEvaluation(evaluation);

        return ObjectResponse.of(
                evaluation,
                EvaluationResponse::new
        );
    }

    @DeleteMapping(value = "/{id}", produces = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete an evaluation",
            description = "Deletes an existing evaluation by its ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Evaluation fixed"),
            @ApiResponse(responseCode = "404", description = "Evaluation not found")
    })
    public void deleteEvaluation(@PathVariable Long id) {
        evaluationService
                .getEvaluation(id)
                .orElseThrow(NotFoundException::new);
        evaluationService.deleteEvaluation(id);
    }
}
