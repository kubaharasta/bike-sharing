package cz.mendelu.bikesharing.domain.ride;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RideRequest {

    @NotNull
    private Long rideId;

    public void toRide(Ride ride) {
        ride.setId(rideId);
    }
}
