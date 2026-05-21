package cz.mendelu.bikesharing.domain.defect;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DefectResponse {

    @NotNull
    private Long id;

    @NotNull
    private Long rideId;

    @NotEmpty
    private String description;

    @NotNull
    private boolean isFixed;

    public DefectResponse(Defect defect) {
        this.id = defect.getId();
        this.rideId = defect.getRide().getId();
        this.description = defect.getDescription();
        this.isFixed = defect.isFixed();
    }
}
