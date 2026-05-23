package cz.mendelu.bikesharing.domain.station;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StationRequest {

    @NotNull
    private String name;

    private String externalStationId;

    public void toStation(Station station) {
        station.setName(name);
        if (externalStationId != null) {
            station.setExternalStationId(externalStationId);
        }
    }
}
