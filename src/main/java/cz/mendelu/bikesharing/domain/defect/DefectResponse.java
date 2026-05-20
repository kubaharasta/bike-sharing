package cz.mendelu.bikesharing.domain.defect;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DefectResponse {

    @NotNull
    private Long id;

    @NotEmpty
    private String description;

    @NotNull
    private boolean isFixed;

    public DefectResponse(Defect defect) {
        this.id = defect.getId();
        this.description = defect.getDescription();
        this.isFixed = defect.isFixed();
    }
}
