package cz.mendelu.bikesharing.domain.statistics;

import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

public class StatisticsResponse {

    @Data
    @AllArgsConstructor
    public static class StationStatistic {
        private String stationName;
        private long rideCount;
    }

    @Data
    @AllArgsConstructor
    public static class StationStatistics {
        private List<StationStatistic> topStartStations;
        private List<StationStatistic> topEndStations;
        private List<StationStatistic> busiestStations;
    }

    @Data
    @AllArgsConstructor
    public static class RouteStatistic {
        private String startStation;
        private String endStation;
        private long rideCount;
    }

    @Data
    @AllArgsConstructor
    public static class DailyRideStatistic {
        private LocalDate date;
        private long rideCount;
    }

    @Data
    @AllArgsConstructor
    public static class HourlyRideStatistic {
        private int hour;
        private long rideCount;
    }

    @Data
    @AllArgsConstructor
    public static class BikeTypeStatistic {
        private BikeType bikeType;
        private long rideCount;
        private double percentage;
        private double averageRideDurationMinutes;
    }

    @Data
    @AllArgsConstructor
    public static class UserTypeStatistic {
        private UserType userType;
        private long rideCount;
        private double percentage;
        private double averageRideDurationMinutes;
    }

    @Data
    @AllArgsConstructor
    public static class DurationStatistics {
        private double averageRideDurationMinutes;
        private double shortestRideDurationMinutes;
        private double longestRideDurationMinutes;
    }

    @Data
    @AllArgsConstructor
    public static class TopDayStatistic {
        private LocalDate date;
        private long rideCount;
    }

    @Data
    @AllArgsConstructor
    public static class WeekdayStatistic {
        private String dayOfWeek;
        private long rideCount;
    }

    @Data
    @AllArgsConstructor
    public static class WeekendStatistic {
        private String periodType;
        private long rideCount;
    }

    @Data
    @AllArgsConstructor
    public static class HeatmapStatistic {
        private String dayOfWeek;
        private int hour;
        private long rideCount;
    }

    @Data
    @AllArgsConstructor
    public static class DurationByHourStatistic {
        private int hour;
        private double averageRideDurationMinutes;
    }

    @Data
    @AllArgsConstructor
    public static class DashboardStatistics {
        private Statistics overview;
        private List<DailyRideStatistic> dailyRides;
        private List<HourlyRideStatistic> hourlyRides;
        private StationStatistics stations;
        private List<RouteStatistic> routes;
        private List<BikeTypeStatistic> bikeTypes;
        private List<UserTypeStatistic> userTypes;
        private DurationStatistics duration;
        private List<TopDayStatistic> topDays;
        private List<WeekdayStatistic> weekdays;
    }
}
