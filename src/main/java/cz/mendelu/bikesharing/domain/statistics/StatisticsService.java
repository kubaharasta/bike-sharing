package cz.mendelu.bikesharing.domain.statistics;

import cz.mendelu.bikesharing.domain.ride.Ride;
import cz.mendelu.bikesharing.domain.ride.RideRepository;
import cz.mendelu.bikesharing.domain.station.Station;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.BikeTypeStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DailyRideStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DashboardStatistics;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DurationByHourStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DurationStatistics;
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
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

import static java.util.stream.Collectors.averagingDouble;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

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
        List<Ride> rides = getRidesInPeriod(from, to);

        long totalRides = rides.size();
        long classicBikeRides = countByBikeType(rides, BikeType.CLASSIC_BIKE);
        long electricBikeRides = countByBikeType(rides, BikeType.ELECTRIC_BIKE);
        long memberRides = countByUserType(rides, UserType.MEMBER);
        long casualRides = countByUserType(rides, UserType.CASUAL);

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
                averageDurationMinutes(rides),
                mostUsedStationName(rides, Ride::getStartStation),
                mostUsedStationName(rides, Ride::getEndStation)
        );
    }

    public StationStatistics getStationStatistics(LocalDate from, LocalDate to, int limit) {
        List<Ride> rides = getRidesInPeriod(from, to);
        int normalizedLimit = normalizeLimit(limit);

        return new StationStatistics(
                toStationStatistics(rides, Ride::getStartStation, normalizedLimit),
                toStationStatistics(rides, Ride::getEndStation, normalizedLimit),
                toStationStatistics(stationUsageStream(rides), normalizedLimit)
        );
    }

    public List<RouteStatistic> getRouteStatistics(LocalDate from, LocalDate to, int limit) {
        return getRouteStatistics(from, to, limit, null);
    }

    public List<RouteStatistic> getRouteStatistics(LocalDate from, LocalDate to, int limit, UserType userType) {
        return getRidesInPeriod(from, to)
                .stream()
                .filter(ride -> userType == null || ride.getUserType() == userType)
                .filter(ride -> ride.getStartStation() != null && ride.getEndStation() != null)
                .collect(groupingBy(this::routeKey, counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<RouteKey, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(entry -> entry.getKey().startStation())
                        .thenComparing(entry -> entry.getKey().endStation()))
                .limit(normalizeLimit(limit))
                .map(entry -> new RouteStatistic(
                        entry.getKey().startStation(),
                        entry.getKey().endStation(),
                        entry.getValue()
                ))
                .toList();
    }

    public List<DailyRideStatistic> getDailyRideStatistics(LocalDate from, LocalDate to) {
        return getRidesInPeriod(from, to)
                .stream()
                .collect(groupingBy(this::rideDate, counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new DailyRideStatistic(entry.getKey(), entry.getValue()))
                .toList();
    }

    public List<HourlyRideStatistic> getHourlyRideStatistics(LocalDate from, LocalDate to) {
        return getRidesInPeriod(from, to)
                .stream()
                .collect(groupingBy(this::rideHour, counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new HourlyRideStatistic(entry.getKey(), entry.getValue()))
                .toList();
    }

    public List<BikeTypeStatistic> getBikeTypeStatistics(LocalDate from, LocalDate to) {
        List<Ride> rides = getRidesInPeriod(from, to);
        long totalRides = rides.size();

        return Arrays.stream(BikeType.values())
                .map(bikeType -> {
                    List<Ride> typeRides = rides.stream()
                            .filter(ride -> ride.getBikeType() == bikeType)
                            .toList();
                    long rideCount = typeRides.size();

                    return new BikeTypeStatistic(
                            bikeType,
                            rideCount,
                            percentage(rideCount, totalRides),
                            averageDurationMinutes(typeRides)
                    );
                })
                .toList();
    }

    public List<UserTypeStatistic> getUserTypeStatistics(LocalDate from, LocalDate to) {
        List<Ride> rides = getRidesInPeriod(from, to);
        long totalRides = rides.size();

        return Arrays.stream(UserType.values())
                .map(userType -> {
                    List<Ride> typeRides = rides.stream()
                            .filter(ride -> ride.getUserType() == userType)
                            .toList();
                    long rideCount = typeRides.size();

                    return new UserTypeStatistic(
                            userType,
                            rideCount,
                            percentage(rideCount, totalRides),
                            averageDurationMinutes(typeRides)
                    );
                })
                .toList();
    }

    public DurationStatistics getDurationStatistics(LocalDate from, LocalDate to) {
        List<Ride> rides = getRidesInPeriod(from, to);

        return new DurationStatistics(
                averageDurationMinutes(rides),
                rides.stream().mapToDouble(this::durationMinutes).min().orElse(0),
                rides.stream().mapToDouble(this::durationMinutes).max().orElse(0)
        );
    }

    public List<TopDayStatistic> getTopDayStatistics(LocalDate from, LocalDate to, int limit) {
        return getRidesInPeriod(from, to)
                .stream()
                .collect(groupingBy(this::rideDate, counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<LocalDate, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(normalizeLimit(limit))
                .map(entry -> new TopDayStatistic(entry.getKey(), entry.getValue()))
                .toList();
    }

    public List<WeekdayStatistic> getWeekdayStatistics(LocalDate from, LocalDate to) {
        return getRidesInPeriod(from, to)
                .stream()
                .collect(groupingBy(ride -> rideDate(ride).getDayOfWeek(), counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new WeekdayStatistic(entry.getKey().name(), entry.getValue()))
                .toList();
    }

    public List<WeekendStatistic> getWeekendStatistics(LocalDate from, LocalDate to) {
        return getRidesInPeriod(from, to)
                .stream()
                .collect(groupingBy(this::periodType, counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new WeekendStatistic(entry.getKey(), entry.getValue()))
                .toList();
    }

    public List<HeatmapStatistic> getHeatmapStatistics(LocalDate from, LocalDate to) {
        return getRidesInPeriod(from, to)
                .stream()
                .collect(groupingBy(this::heatmapKey, counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<HeatmapKey, Long>comparingByKey())
                .map(entry -> new HeatmapStatistic(
                        entry.getKey().dayOfWeek().name(),
                        entry.getKey().hour(),
                        entry.getValue()
                ))
                .toList();
    }

    public List<DurationByHourStatistic> getDurationByHourStatistics(LocalDate from, LocalDate to) {
        return getRidesInPeriod(from, to)
                .stream()
                .collect(groupingBy(this::rideHour, averagingDouble(this::durationMinutes)))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new DurationByHourStatistic(entry.getKey(), entry.getValue()))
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

    private List<Ride> getRidesInPeriod(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return rideRepository.findAll()
                .stream()
                .filter(ride -> !ride.getStartedAt().before(fromDate))
                .filter(ride -> ride.getStartedAt().before(toDate))
                .toList();
    }

    private long countByBikeType(List<Ride> rides, BikeType bikeType) {
        return rides.stream()
                .filter(ride -> ride.getBikeType() == bikeType)
                .count();
    }

    private long countByUserType(List<Ride> rides, UserType userType) {
        return rides.stream()
                .filter(ride -> ride.getUserType() == userType)
                .count();
    }

    private String mostUsedStationName(List<Ride> rides, Function<Ride, Station> stationGetter) {
        return toStationStatistics(rides, stationGetter, 1)
                .stream()
                .findFirst()
                .map(StationStatistic::getStationName)
                .orElse(null);
    }

    private List<StationStatistic> toStationStatistics(
            List<Ride> rides,
            Function<Ride, Station> stationGetter,
            int limit
    ) {
        return toStationStatistics(
                rides.stream()
                        .map(stationGetter)
                        .filter(Objects::nonNull)
                        .map(Station::getName),
                limit
        );
    }

    private List<StationStatistic> toStationStatistics(Stream<String> stationNames, int limit) {
        return stationNames
                .collect(groupingBy(Function.identity(), counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .map(entry -> new StationStatistic(entry.getKey(), entry.getValue()))
                .toList();
    }

    private Stream<String> stationUsageStream(List<Ride> rides) {
        return rides.stream()
                .flatMap(ride -> Stream.of(ride.getStartStation(), ride.getEndStation()))
                .filter(Objects::nonNull)
                .map(Station::getName);
    }

    private RouteKey routeKey(Ride ride) {
        return new RouteKey(ride.getStartStation().getName(), ride.getEndStation().getName());
    }

    private HeatmapKey heatmapKey(Ride ride) {
        return new HeatmapKey(rideDate(ride).getDayOfWeek(), rideHour(ride));
    }

    private String periodType(Ride ride) {
        DayOfWeek dayOfWeek = rideDate(ride).getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY
                ? "WEEKEND"
                : "WEEKDAY";
    }

    private double averageDurationMinutes(List<Ride> rides) {
        return rides.stream()
                .mapToDouble(this::durationMinutes)
                .average()
                .orElse(0);
    }

    private double durationMinutes(Ride ride) {
        return (ride.getEndedAt().getTime() - ride.getStartedAt().getTime()) / 60_000.0;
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

    private LocalDate rideDate(Ride ride) {
        return ride.getStartedAt().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private int rideHour(Ride ride) {
        return ride.getStartedAt().toInstant()
                .atZone(ZoneId.systemDefault())
                .getHour();
    }

    private record RouteKey(String startStation, String endStation) {
    }

    private record HeatmapKey(DayOfWeek dayOfWeek, int hour) implements Comparable<HeatmapKey> {

        @Override
        public int compareTo(HeatmapKey other) {
            int dayComparison = Integer.compare(dayOfWeek.getValue(), other.dayOfWeek.getValue());
            if (dayComparison != 0) {
                return dayComparison;
            }
            return Integer.compare(hour, other.hour);
        }
    }
}
