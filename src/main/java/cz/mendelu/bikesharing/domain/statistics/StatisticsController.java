package cz.mendelu.bikesharing.domain.statistics;

import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.BikeTypeStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DailyRideStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DurationStatistics;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.HourlyRideStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.RouteStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.StationStatistics;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.UserTypeStatistic;
import cz.mendelu.bikesharing.utils.response.ArrayResponse;
import cz.mendelu.bikesharing.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("statistics")
@Validated
@Tag(
        name = "Statistics",
        description = "Overview statistics for the bike-sharing system"
)
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping(value = "", produces = "application/json")
    @Operation(
            summary = "Get system statistics",
            description = "Returns aggregated statistics for the entire bike-sharing system."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ObjectResponse<Statistics> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        var statistics = statisticsService.getStatistics(from, to);
        return new ObjectResponse<>(statistics, 1);
    }

    @GetMapping(value = "stations", produces = "application/json")
    @Operation(
            summary = "Get station statistics",
            description = "Returns top start, top end, and busiest stations."
    )
    public ObjectResponse<StationStatistics> getStationStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return new ObjectResponse<>(statisticsService.getStationStatistics(from, to, limit), 1);
    }

    @GetMapping(value = "routes", produces = "application/json")
    @Operation(
            summary = "Get route statistics",
            description = "Returns the most popular routes between stations."
    )
    public ArrayResponse<RouteStatistic> getRouteStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "10") int limit
    ) {
        var routes = statisticsService.getRouteStatistics(from, to, limit);
        return new ArrayResponse<>(routes, routes.size(), 1);
    }

    @GetMapping(value = "daily", produces = "application/json")
    @Operation(
            summary = "Get daily ride statistics",
            description = "Returns ride counts grouped by day."
    )
    public ArrayResponse<DailyRideStatistic> getDailyRideStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        var dailyStats = statisticsService.getDailyRideStatistics(from, to);
        return new ArrayResponse<>(dailyStats, dailyStats.size(), 1);
    }

    @GetMapping(value = "hours", produces = "application/json")
    @Operation(
            summary = "Get hourly ride statistics",
            description = "Returns ride counts grouped by hour of day."
    )
    public ArrayResponse<HourlyRideStatistic> getHourlyRideStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        var hourlyStats = statisticsService.getHourlyRideStatistics(from, to);
        return new ArrayResponse<>(hourlyStats, hourlyStats.size(), 1);
    }

    @GetMapping(value = "bike-types", produces = "application/json")
    @Operation(
            summary = "Get bike type statistics",
            description = "Returns counts, percentages, and average ride durations by bike type."
    )
    public ArrayResponse<BikeTypeStatistic> getBikeTypeStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        var bikeTypeStats = statisticsService.getBikeTypeStatistics(from, to);
        return new ArrayResponse<>(bikeTypeStats, bikeTypeStats.size(), 1);
    }

    @GetMapping(value = "users", produces = "application/json")
    @Operation(
            summary = "Get user type statistics",
            description = "Returns counts, percentages, and average ride durations by user type."
    )
    public ArrayResponse<UserTypeStatistic> getUserTypeStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        var userTypeStats = statisticsService.getUserTypeStatistics(from, to);
        return new ArrayResponse<>(userTypeStats, userTypeStats.size(), 1);
    }

    @GetMapping(value = "duration", produces = "application/json")
    @Operation(
            summary = "Get ride duration statistics",
            description = "Returns average, shortest, and longest ride durations."
    )
    public ObjectResponse<DurationStatistics> getDurationStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return new ObjectResponse<>(statisticsService.getDurationStatistics(from, to), 1);
    }
}
