package cz.mendelu.bikesharing.domain.statistics;

import cz.mendelu.bikesharing.domain.ride.RideRepository;
import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatisticsService {

    private final RideRepository rideRepository;

    public StatisticsService(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    public Statistics getStatistics() {
        return new Statistics(
                rideRepository.count(),
                rideRepository.countByBikeType(BikeType.CLASSIC_BIKE),
                rideRepository.countByBikeType(BikeType.ELECTRIC_BIKE),
                rideRepository.countByUserType(UserType.MEMBER),
                rideRepository.countByUserType(UserType.CASUAL),
                rideRepository.getAverageRideDurationMinutes(),
                findFirstOrNull(rideRepository.findMostUsedStartStationName(PageRequest.of(0, 1))),
                findFirstOrNull(rideRepository.findMostUsedEndStationName(PageRequest.of(0, 1)))
        );
    }

    private String findFirstOrNull(List<String> values) {
        return values.isEmpty() ? null : values.get(0);
    }
}
