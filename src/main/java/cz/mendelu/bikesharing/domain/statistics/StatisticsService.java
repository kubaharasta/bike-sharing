package cz.mendelu.bikesharing.domain.statistics;

import org.springframework.stereotype.Service;

@Service
public class StatisticsService {

    public Statistics getStatistics() {
        return new Statistics();
    }
}
