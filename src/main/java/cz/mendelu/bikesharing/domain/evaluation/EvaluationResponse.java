package cz.mendelu.bikesharing.domain.evaluation;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EvaluationResponse {

    @NotNull
    private Long id;

    @NotNull
    private Long rideId;

    @NotNull
    private int rating;

    private String description;

    public EvaluationResponse(Evaluation evaluation) {
        this.id = evaluation.getId();
        this.rideId = evaluation.getRide().getId();
        this.rating = evaluation.getRating();
        this.description = evaluation.getDescription();
    }
}
