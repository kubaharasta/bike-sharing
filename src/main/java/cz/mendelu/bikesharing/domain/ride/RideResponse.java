package cz.mendelu.bikesharing.domain.ride;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RideResponse {

    @NotNull
    private Long id;

    @NotEmpty
    private String name;

    public RideResponse(Ride ride) {
        this.id = ride.getId();
    }
}
