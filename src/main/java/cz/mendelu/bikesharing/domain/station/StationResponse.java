package cz.mendelu.bikesharing.domain.station;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StationResponse {

    @NotNull
    private Long id;

    @NotEmpty
    private String name;

    @NotEmpty
    private String externalStationId;

    public StationResponse(Station station) {
        this.id = station.getId();
        this.name = station.getName();
        this.externalStationId = station.getExternalStationId();
    }
}
