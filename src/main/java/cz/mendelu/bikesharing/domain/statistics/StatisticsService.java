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
import org.springframework.jdbc.core.JdbcTemplate;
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

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

@Service
public class StatisticsService {

    private final RideRepository rideRepository;
    private final JdbcTemplate jdbcTemplate;

    public StatisticsService(RideRepository rideRepository, JdbcTemplate jdbcTemplate) {
        this.rideRepository = rideRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public Statistics getStatistics() {
        return getStatistics(null, null);
    }

    public Statistics getStatistics(LocalDate from, LocalDate to) {
        List<Ride> rides = getRidesInPeriod(from, to);
        return getStatistics(rides);
    }

    private Statistics getStatistics(List<Ride> rides) {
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
        return getStationStatistics(rides, limit);
    }

    private StationStatistics getStationStatistics(List<Ride> rides, int limit) {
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
        return getRouteStatistics(getRidesInPeriod(from, to), limit, userType);
    }

    private List<RouteStatistic> getRouteStatistics(List<Ride> rides, int limit, UserType userType) {
        return rides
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
        return getDailyRideStatistics(getRidesInPeriod(from, to));
    }

    private List<DailyRideStatistic> getDailyRideStatistics(List<Ride> rides) {
        return rides
                .stream()
                .collect(groupingBy(this::rideDate, counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new DailyRideStatistic(entry.getKey(), entry.getValue()))
                .toList();
    }

    public List<HourlyRideStatistic> getHourlyRideStatistics(LocalDate from, LocalDate to) {
        return getHourlyRideStatistics(getRidesInPeriod(from, to));
    }

    private List<HourlyRideStatistic> getHourlyRideStatistics(List<Ride> rides) {
        return rides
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
        return getBikeTypeStatistics(rides);
    }

    private List<BikeTypeStatistic> getBikeTypeStatistics(List<Ride> rides) {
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
        return getUserTypeStatistics(rides);
    }

    private List<UserTypeStatistic> getUserTypeStatistics(List<Ride> rides) {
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
        return getDurationStatistics(rides);
    }

    private DurationStatistics getDurationStatistics(List<Ride> rides) {
        return new DurationStatistics(
                averageDurationMinutes(rides),
                rides.stream().mapToDouble(this::durationMinutes).min().orElse(0),
                rides.stream().mapToDouble(this::durationMinutes).max().orElse(0)
        );
    }

    public List<TopDayStatistic> getTopDayStatistics(LocalDate from, LocalDate to, int limit) {
        return getTopDayStatistics(getRidesInPeriod(from, to), limit);
    }

    private List<TopDayStatistic> getTopDayStatistics(List<Ride> rides, int limit) {
        return rides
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
        return getWeekdayStatistics(getRidesInPeriod(from, to));
    }

    private List<WeekdayStatistic> getWeekdayStatistics(List<Ride> rides) {
        return rides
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
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);
        
        return jdbcTemplate.query("""
                select extract(isodow from started_at)::int as weekday, 
                       extract(hour from started_at)::int as ride_hour, 
                       count(*) as ride_count
                from ride
                where started_at >= ? and started_at < ?
                group by weekday, ride_hour
                order by weekday, ride_hour
                """, (rs, rowNum) -> new HeatmapStatistic(
                DayOfWeek.of(rs.getInt("weekday")).name(),
                rs.getInt("ride_hour"),
                rs.getLong("ride_count")
        ), fromDate, toDate);
    }

    public List<DurationByHourStatistic> getDurationByHourStatistics(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return jdbcTemplate.query("""
                select extract(hour from started_at)::int as ride_hour, 
                       coalesce(avg(extract(epoch from (ended_at - started_at)) / 60.0), 0) as average_duration
                from ride
                where started_at >= ? and started_at < ?
                group by ride_hour
                order by ride_hour
                """, (rs, rowNum) -> new DurationByHourStatistic(
                rs.getInt("ride_hour"),
                rs.getDouble("average_duration")
        ), fromDate, toDate);
    }

    public DashboardStatistics getDashboardStatistics(LocalDate from, LocalDate to, int limit) {
        int normalizedLimit = normalizeLimit(limit);
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        return new DashboardStatistics(
                getDashboardOverview(fromDate, toDate),
                getDashboardDailyRides(fromDate, toDate),
                getDashboardHourlyRides(fromDate, toDate),
                getDashboardStationStatistics(fromDate, toDate, normalizedLimit),
                getDashboardRoutes(fromDate, toDate, normalizedLimit),
                getDashboardBikeTypes(fromDate, toDate),
                getDashboardUserTypes(fromDate, toDate),
                getDashboardDuration(fromDate, toDate),
                getDashboardTopDays(fromDate, toDate, normalizedLimit),
                getDashboardWeekdays(fromDate, toDate)
        );
    }

    private List<Ride> getRidesInPeriod(LocalDate from, LocalDate to) {
        Date fromDate = toStartDate(from);
        Date toDate = toExclusiveEndDate(to);

        // return rideRepository.findByStartedAtGreaterThanEqualAndStartedAtLessThan(fromDate, toDate);
        // only top 5000 newest rides to prevent timeouts
        return rideRepository.findTop5000ByStartedAtGreaterThanEqualAndStartedAtLessThanOrderByStartedAtDesc(fromDate, toDate);
    }

    private Statistics getDashboardOverview(Date fromDate, Date toDate) {
        Statistics overview = jdbcTemplate.queryForObject("""
                select
                    count(*) as total_rides,
                    count(*) filter (where bike_type = 'CLASSIC_BIKE') as classic_bike_rides,
                    count(*) filter (where bike_type = 'ELECTRIC_BIKE') as electric_bike_rides,
                    count(*) filter (where user_type = 'MEMBER') as member_rides,
                    count(*) filter (where user_type = 'CASUAL') as casual_rides,
                    coalesce(avg(extract(epoch from (ended_at - started_at)) / 60.0), 0) as average_duration
                from ride
                where started_at >= ? and started_at < ?
                """, (rs, rowNum) -> {
                    long totalRides = rs.getLong("total_rides");
                    long classicBikeRides = rs.getLong("classic_bike_rides");
                    long electricBikeRides = rs.getLong("electric_bike_rides");
                    long memberRides = rs.getLong("member_rides");
                    long casualRides = rs.getLong("casual_rides");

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
                            rs.getDouble("average_duration"),
                            null,
                            null
                    );
                }, fromDate, toDate);

        overview.setMostUsedStartStation(getTopStationName("""
                select s.name
                from ride r
                join station s on s.id = r.start_station_id
                where r.started_at >= ? and r.started_at < ?
                group by s.name
                order by count(*) desc, s.name
                limit 1
                """, fromDate, toDate));
        overview.setMostUsedEndStation(getTopStationName("""
                select s.name
                from ride r
                join station s on s.id = r.end_station_id
                where r.started_at >= ? and r.started_at < ?
                group by s.name
                order by count(*) desc, s.name
                limit 1
                """, fromDate, toDate));
        return overview;
    }

    private String getTopStationName(String sql, Date fromDate, Date toDate) {
        List<String> stationNames = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("name"), fromDate, toDate);
        return stationNames.stream().findFirst().orElse(null);
    }

    private List<DailyRideStatistic> getDashboardDailyRides(Date fromDate, Date toDate) {
        return jdbcTemplate.query("""
                select started_at::date as ride_date, count(*) as ride_count
                from ride
                where started_at >= ? and started_at < ?
                group by started_at::date
                order by ride_date
                """, (rs, rowNum) -> new DailyRideStatistic(
                rs.getDate("ride_date").toLocalDate(),
                rs.getLong("ride_count")
        ), fromDate, toDate);
    }

    private List<HourlyRideStatistic> getDashboardHourlyRides(Date fromDate, Date toDate) {
        return jdbcTemplate.query("""
                select extract(hour from started_at)::int as ride_hour, count(*) as ride_count
                from ride
                where started_at >= ? and started_at < ?
                group by ride_hour
                order by ride_hour
                """, (rs, rowNum) -> new HourlyRideStatistic(
                rs.getInt("ride_hour"),
                rs.getLong("ride_count")
        ), fromDate, toDate);
    }

    private StationStatistics getDashboardStationStatistics(Date fromDate, Date toDate, int limit) {
        return new StationStatistics(
                getDashboardStationRanking("""
                        select s.name as station_name, count(*) as ride_count
                        from ride r
                        join station s on s.id = r.start_station_id
                        where r.started_at >= ? and r.started_at < ?
                        group by s.name
                        order by ride_count desc, s.name
                        limit ?
                        """, fromDate, toDate, limit),
                getDashboardStationRanking("""
                        select s.name as station_name, count(*) as ride_count
                        from ride r
                        join station s on s.id = r.end_station_id
                        where r.started_at >= ? and r.started_at < ?
                        group by s.name
                        order by ride_count desc, s.name
                        limit ?
                        """, fromDate, toDate, limit),
                getDashboardStationRanking("""
                        select station_name, count(*) as ride_count
                        from (
                            select s.name as station_name
                            from ride r
                            join station s on s.id = r.start_station_id
                            where r.started_at >= ? and r.started_at < ?
                            union all
                            select s.name as station_name
                            from ride r
                            join station s on s.id = r.end_station_id
                            where r.started_at >= ? and r.started_at < ?
                        ) stations
                        group by station_name
                        order by ride_count desc, station_name
                        limit ?
                        """, fromDate, toDate, fromDate, toDate, limit)
        );
    }

    private List<StationStatistic> getDashboardStationRanking(String sql, Object... args) {
        return jdbcTemplate.query(sql, (rs, rowNum) -> new StationStatistic(
                rs.getString("station_name"),
                rs.getLong("ride_count")
        ), args);
    }

    private List<RouteStatistic> getDashboardRoutes(Date fromDate, Date toDate, int limit) {
        return jdbcTemplate.query("""
                select start_station.name as start_station, end_station.name as end_station, count(*) as ride_count
                from ride r
                join station start_station on start_station.id = r.start_station_id
                join station end_station on end_station.id = r.end_station_id
                where r.started_at >= ? and r.started_at < ?
                group by start_station.name, end_station.name
                order by ride_count desc, start_station.name, end_station.name
                limit ?
                """, (rs, rowNum) -> new RouteStatistic(
                rs.getString("start_station"),
                rs.getString("end_station"),
                rs.getLong("ride_count")
        ), fromDate, toDate, limit);
    }

    private List<BikeTypeStatistic> getDashboardBikeTypes(Date fromDate, Date toDate) {
        Map<BikeType, BikeTypeStatistic> statistics = jdbcTemplate.query("""
                select bike_type, count(*) as ride_count,
                       coalesce(avg(extract(epoch from (ended_at - started_at)) / 60.0), 0) as average_duration
                from ride
                where started_at >= ? and started_at < ?
                group by bike_type
                """, (rs, rowNum) -> {
            BikeType bikeType = BikeType.valueOf(rs.getString("bike_type"));
            long rideCount = rs.getLong("ride_count");
            return new BikeTypeStatistic(bikeType, rideCount, 0, rs.getDouble("average_duration"));
        }, fromDate, toDate).stream().collect(java.util.stream.Collectors.toMap(BikeTypeStatistic::getBikeType, Function.identity()));

        long totalRides = statistics.values().stream().mapToLong(BikeTypeStatistic::getRideCount).sum();
        return Arrays.stream(BikeType.values())
                .map(bikeType -> {
                    BikeTypeStatistic statistic = statistics.get(bikeType);
                    if (statistic == null) {
                        return new BikeTypeStatistic(bikeType, 0, 0, 0);
                    }
                    return new BikeTypeStatistic(
                            bikeType,
                            statistic.getRideCount(),
                            percentage(statistic.getRideCount(), totalRides),
                            statistic.getAverageRideDurationMinutes()
                    );
                })
                .toList();
    }

    private List<UserTypeStatistic> getDashboardUserTypes(Date fromDate, Date toDate) {
        Map<UserType, UserTypeStatistic> statistics = jdbcTemplate.query("""
                select user_type, count(*) as ride_count,
                       coalesce(avg(extract(epoch from (ended_at - started_at)) / 60.0), 0) as average_duration
                from ride
                where started_at >= ? and started_at < ?
                group by user_type
                """, (rs, rowNum) -> {
            UserType userType = UserType.valueOf(rs.getString("user_type"));
            long rideCount = rs.getLong("ride_count");
            return new UserTypeStatistic(userType, rideCount, 0, rs.getDouble("average_duration"));
        }, fromDate, toDate).stream().collect(java.util.stream.Collectors.toMap(UserTypeStatistic::getUserType, Function.identity()));

        long totalRides = statistics.values().stream().mapToLong(UserTypeStatistic::getRideCount).sum();
        return Arrays.stream(UserType.values())
                .map(userType -> {
                    UserTypeStatistic statistic = statistics.get(userType);
                    if (statistic == null) {
                        return new UserTypeStatistic(userType, 0, 0, 0);
                    }
                    return new UserTypeStatistic(
                            userType,
                            statistic.getRideCount(),
                            percentage(statistic.getRideCount(), totalRides),
                            statistic.getAverageRideDurationMinutes()
                    );
                })
                .toList();
    }

    private DurationStatistics getDashboardDuration(Date fromDate, Date toDate) {
        return jdbcTemplate.queryForObject("""
                select coalesce(avg(extract(epoch from (ended_at - started_at)) / 60.0), 0) as average_duration,
                       coalesce(min(extract(epoch from (ended_at - started_at)) / 60.0), 0) as shortest_duration,
                       coalesce(max(extract(epoch from (ended_at - started_at)) / 60.0), 0) as longest_duration
                from ride
                where started_at >= ? and started_at < ?
                """, (rs, rowNum) -> new DurationStatistics(
                rs.getDouble("average_duration"),
                rs.getDouble("shortest_duration"),
                rs.getDouble("longest_duration")
        ), fromDate, toDate);
    }

    private List<TopDayStatistic> getDashboardTopDays(Date fromDate, Date toDate, int limit) {
        return jdbcTemplate.query("""
                select started_at::date as ride_date, count(*) as ride_count
                from ride
                where started_at >= ? and started_at < ?
                group by started_at::date
                order by ride_count desc, ride_date
                limit ?
                """, (rs, rowNum) -> new TopDayStatistic(
                rs.getDate("ride_date").toLocalDate(),
                rs.getLong("ride_count")
        ), fromDate, toDate, limit);
    }

    private List<WeekdayStatistic> getDashboardWeekdays(Date fromDate, Date toDate) {
        return jdbcTemplate.query("""
                select extract(isodow from started_at)::int as weekday, count(*) as ride_count
                from ride
                where started_at >= ? and started_at < ?
                group by weekday
                order by weekday
                """, (rs, rowNum) -> new WeekdayStatistic(
                DayOfWeek.of(rs.getInt("weekday")).name(),
                rs.getLong("ride_count")
        ), fromDate, toDate);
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
