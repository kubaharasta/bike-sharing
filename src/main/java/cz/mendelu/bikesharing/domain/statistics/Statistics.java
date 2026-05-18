package cz.mendelu.bikesharing.domain.statistics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Statistics {

    private long totalRides;
    private long classicBikeRides;
    private long electricBikeRides;
    private long memberRides;
    private long casualRides;
    private double averageRideDurationMinutes;
    private String mostUsedStartStation;
    private String mostUsedEndStation;
}
