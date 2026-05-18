package cz.mendelu.bikesharing.domain.statistics;

import cz.mendelu.bikesharing.domain.ride.RideRepository;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.BikeTypeStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DailyRideStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DashboardStatistics;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DurationStatistics;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DurationByHourStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.HeatmapStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.HourlyRideStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.RouteStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.StationStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.StationStatistics;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.TopDayStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.UserTypeStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.WeekdayStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.WeekendStatistic;
import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
public class StatisticsService {

    private final RideRepository rideRepository;

    public StatisticsService(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    public Statistics getStatistics() {
        return getStatistics(null, null);
    }

    public Statistics getStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        long totalRides = rideRepository.countRides(fromDate, toDate);
        long classicBikeRides = rideRepository.countByBikeTypeAndPeriod(BikeType.CLASSIC_BIKE, fromDate, toDate);
        long electricBikeRides = rideRepository.countByBikeTypeAndPeriod(BikeType.ELECTRIC_BIKE, fromDate, toDate);
        long memberRides = rideRepository.countByUserTypeAndPeriod(UserType.MEMBER, fromDate, toDate);
        long casualRides = rideRepository.countByUserTypeAndPeriod(UserType.CASUAL, fromDate, toDate);

        return new Statistics(
                totalRides,
                classicBikeRides,
                electricBikeRides,
                percentage(classicBikeRides, totalRides),
                percentage(electricBikeRides, totalRides),
                memberRides,
                casualRides,
                percentage(memberRides, totalRides),
                percentage(casualRides, totalRides),
                rideRepository.getAverageRideDurationMinutes(fromDate, toDate),
                findFirstStationName(rideRepository.findTopStartStations(fromDate, toDate, PageRequest.of(0, 1))),
                findFirstStationName(rideRepository.findTopEndStations(fromDate, toDate, PageRequest.of(0, 1)))
        );
    }

    public StationStatistics getStationStatistics(LocalDate from, LocalDate to, int limit) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);
        PageRequest pageRequest = PageRequest.of(0, normalizeLimit(limit));

        return new StationStatistics(
                toStationStatistics(rideRepository.findTopStartStations(fromDate, toDate, pageRequest)),
                toStationStatistics(rideRepository.findTopEndStations(fromDate, toDate, pageRequest)),
                toStationStatistics(rideRepository.findBusiestStations(fromDate, toDate, pageRequest))
        );
    }

    public List<RouteStatistic> getRouteStatistics(LocalDate from, LocalDate to, int limit) {
        return getRouteStatistics(from, to, limit, null);
    }

    public List<RouteStatistic> getRouteStatistics(LocalDate from, LocalDate to, int limit, UserType userType) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);
        PageRequest pageRequest = PageRequest.of(0, normalizeLimit(limit));

        List<Object[]> rows = userType == null
                ? rideRepository.findTopRoutes(fromDate, toDate, pageRequest)
                : rideRepository.findTopRoutesByUserType(fromDate, toDate, userType, pageRequest);

        return rows
                .stream()
                .map(row -> new RouteStatistic((String) row[0], (String) row[1], toLong(row[2])))
                .toList();
    }

    public List<DailyRideStatistic> getDailyRideStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return rideRepository.findDailyRideCounts(fromDate, toDate)
                .stream()
                .map(row -> new DailyRideStatistic(toLocalDate(row[0]), toLong(row[1])))
                .toList();
    }

    public List<HourlyRideStatistic> getHourlyRideStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return rideRepository.findHourlyRideCounts(fromDate, toDate)
                .stream()
                .map(row -> new HourlyRideStatistic(toInteger(row[0]), toLong(row[1])))
                .toList();
    }

    public List<BikeTypeStatistic> getBikeTypeStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);
        long totalRides = rideRepository.countRides(fromDate, toDate);

        return Arrays.stream(BikeType.values())
                .map(bikeType -> {
                    long rideCount = rideRepository.countByBikeTypeAndPeriod(bikeType, fromDate, toDate);
                    return new BikeTypeStatistic(
                            bikeType,
                            rideCount,
                            percentage(rideCount, totalRides),
                            rideRepository.getAverageRideDurationMinutesByBikeType(bikeType.name(), fromDate, toDate)
                    );
                })
                .toList();
    }

    public List<UserTypeStatistic> getUserTypeStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);
        long totalRides = rideRepository.countRides(fromDate, toDate);

        return Arrays.stream(UserType.values())
                .map(userType -> {
                    long rideCount = rideRepository.countByUserTypeAndPeriod(userType, fromDate, toDate);
                    return new UserTypeStatistic(
                            userType,
                            rideCount,
                            percentage(rideCount, totalRides),
                            rideRepository.getAverageRideDurationMinutesByUserType(userType.name(), fromDate, toDate)
                    );
                })
                .toList();
    }

    public DurationStatistics getDurationStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return new DurationStatistics(
                rideRepository.getAverageRideDurationMinutes(fromDate, toDate),
                rideRepository.getShortestRideDurationMinutes(fromDate, toDate),
                rideRepository.getLongestRideDurationMinutes(fromDate, toDate)
        );
    }

    public List<TopDayStatistic> getTopDayStatistics(LocalDate from, LocalDate to, int limit) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return rideRepository.findTopRideDays(fromDate, toDate, PageRequest.of(0, normalizeLimit(limit)))
                .stream()
                .map(row -> new TopDayStatistic(toLocalDate(row[0]), toLong(row[1])))
                .toList();
    }

    public List<WeekdayStatistic> getWeekdayStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return rideRepository.findWeekdayRideCounts(fromDate, toDate)
                .stream()
                .map(row -> new WeekdayStatistic(toDayOfWeekName(row[0]), toLong(row[1])))
                .toList();
    }

    public List<WeekendStatistic> getWeekendStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return rideRepository.findWeekendRideCounts(fromDate, toDate)
                .stream()
                .map(row -> new WeekendStatistic((String) row[0], toLong(row[1])))
                .toList();
    }

    public List<HeatmapStatistic> getHeatmapStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return rideRepository.findRideHeatmap(fromDate, toDate)
                .stream()
                .map(row -> new HeatmapStatistic(toDayOfWeekName(row[0]), toInteger(row[1]), toLong(row[2])))
                .toList();
    }

    public List<DurationByHourStatistic> getDurationByHourStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return rideRepository.findAverageDurationByHour(fromDate, toDate)
                .stream()
                .map(row -> new DurationByHourStatistic(toInteger(row[0]), toDouble(row[1])))
                .toList();
    }

    public DashboardStatistics getDashboardStatistics(LocalDate from, LocalDate to, int limit) {
        int normalizedLimit = normalizeLimit(limit);

        return new DashboardStatistics(
                getStatistics(from, to),
                getDailyRideStatistics(from, to),
                getHourlyRideStatistics(from, to),
                getStationStatistics(from, to, normalizedLimit),
                getRouteStatistics(from, to, normalizedLimit),
                getBikeTypeStatistics(from, to),
                getUserTypeStatistics(from, to),
                getDurationStatistics(from, to),
                getTopDayStatistics(from, to, normalizedLimit),
                getWeekdayStatistics(from, to)
        );
    }

    private List<StationStatistic> toStationStatistics(List<Object[]> rows) {
        return rows.stream()
                .map(row -> new StationStatistic((String) row[0], toLong(row[1])))
                .toList();
    }

    private String findFirstStationName(List<Object[]> rows) {
        return rows.isEmpty() ? null : (String) rows.get(0)[0];
    }

    private double percentage(long value, long total) {
        if (total == 0) {
            return 0;
        }
        return (value * 100.0) / total;
    }

    private int normalizeLimit(int limit) {
        return Math.max(1, Math.min(limit, 100));
    }

    private Date toStartDate(LocalDate date) {
        if (date == null) {
            return Date.from(LocalDate.of(1970, 1, 1)
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant());
        }
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private Date toExclusiveEndDate(LocalDate date) {
        if (date == null) {
            return Date.from(LocalDate.of(2100, 1, 1)
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant());
        }
        return Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private LocalDate toLocalDate(Object value) {
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate();
        }
        if (value instanceof Date date) {
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        throw new IllegalArgumentException("Unsupported date value: " + value);
    }

    private long toLong(Object value) {
        return ((Number) value).longValue();
    }

    private int toInteger(Object value) {
        return ((Number) value).intValue();
    }

    private double toDouble(Object value) {
        return ((Number) value).doubleValue();
    }

    private String toDayOfWeekName(Object value) {
        return switch (toInteger(value)) {
            case 1 -> "MONDAY";
            case 2 -> "TUESDAY";
            case 3 -> "WEDNESDAY";
            case 4 -> "THURSDAY";
            case 5 -> "FRIDAY";
            case 6 -> "SATURDAY";
            case 7 -> "SUNDAY";
            default -> "UNKNOWN";
        };
    }
}
