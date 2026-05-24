package cz.mendelu.bikesharing.domain.statistics;

import cz.mendelu.bikesharing.domain.ride.Ride;
import cz.mendelu.bikesharing.domain.ride.RideRepository;
import cz.mendelu.bikesharing.domain.station.Station;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.DurationStatistics;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.RouteStatistic;
import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.StationStatistics;
import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class StatisticsServiceUnitTest {

    private RideRepository rideRepository;
    private StatisticsService statisticsService;

    @BeforeEach
    public void setup() {
        rideRepository = mock(RideRepository.class);
        statisticsService = new StatisticsService(rideRepository, mock(JdbcTemplate.class));
        when(rideRepository.findTop5000ByStartedAtGreaterThanEqualAndStartedAtLessThanOrderByStartedAtDesc(any(), any()))
                .thenReturn(rides());
    }

    @Test
    public void testGetStatistics_CalculatesOverview() {
        // when
        Statistics statistics = statisticsService.getStatistics(
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        );

        // then
        assertThat(statistics.getTotalRides(), equalTo(3L));
        assertThat(statistics.getClassicBikeRides(), equalTo(2L));
        assertThat(statistics.getElectricBikeRides(), equalTo(1L));
        assertThat(statistics.getMemberRides(), equalTo(2L));
        assertThat(statistics.getCasualRides(), equalTo(1L));
        assertThat(statistics.getClassicBikePercentage(), closeTo(66.66, 0.01));
        assertThat(statistics.getAverageRideDurationMinutes(), closeTo(20.0, 0.01));
        assertThat(statistics.getMostUsedStartStation(), equalTo("A"));
        assertThat(statistics.getMostUsedEndStation(), equalTo("B"));
    }

    @Test
    public void testGetStationStatistics_CalculatesTopStations() {
        // when
        StationStatistics statistics = statisticsService.getStationStatistics(null, null, 2);

        // then
        assertThat(statistics.getTopStartStations().get(0).getStationName(), equalTo("A"));
        assertThat(statistics.getTopStartStations().get(0).getRideCount(), equalTo(2L));
        assertThat(statistics.getTopEndStations().get(0).getStationName(), equalTo("B"));
        assertThat(statistics.getBusiestStations().get(0).getStationName(), equalTo("B"));
        assertThat(statistics.getBusiestStations().get(0).getRideCount(), equalTo(3L));
    }

    @Test
    public void testGetRouteStatistics_FiltersByUserTypeAndSortsByCount() {
        // when
        List<RouteStatistic> routes = statisticsService.getRouteStatistics(null, null, 10, UserType.MEMBER);

        // then
        assertThat(routes.size(), equalTo(1));
        assertThat(routes.get(0).getStartStation(), equalTo("A"));
        assertThat(routes.get(0).getEndStation(), equalTo("B"));
        assertThat(routes.get(0).getRideCount(), equalTo(2L));
    }

    @Test
    public void testGetDurationStatistics_CalculatesAverageMinAndMax() {
        // when
        DurationStatistics duration = statisticsService.getDurationStatistics(null, null);

        // then
        assertThat(duration.getAverageRideDurationMinutes(), closeTo(20.0, 0.01));
        assertThat(duration.getShortestRideDurationMinutes(), closeTo(10.0, 0.01));
        assertThat(duration.getLongestRideDurationMinutes(), closeTo(30.0, 0.01));
    }

    @Test
    public void testGetWeekendStatistics_SplitsWeekdayAndWeekend() {
        // when
        var statistics = statisticsService.getWeekendStatistics(null, null);

        // then
        assertThat(statistics.get(0).getPeriodType(), equalTo("WEEKDAY"));
        assertThat(statistics.get(0).getRideCount(), equalTo(1L));
        assertThat(statistics.get(1).getPeriodType(), equalTo("WEEKEND"));
        assertThat(statistics.get(1).getRideCount(), equalTo(2L));
    }

    private List<Ride> rides() {
        Station stationA = station("A");
        Station stationB = station("B");
        Station stationC = station("C");

        return List.of(
                ride("r1", BikeType.CLASSIC_BIKE, UserType.MEMBER, stationA, stationB,
                        LocalDateTime.of(2026, 4, 4, 10, 0),
                        LocalDateTime.of(2026, 4, 4, 10, 10)),
                ride("r2", BikeType.ELECTRIC_BIKE, UserType.CASUAL, stationC, stationB,
                        LocalDateTime.of(2026, 4, 5, 11, 0),
                        LocalDateTime.of(2026, 4, 5, 11, 20)),
                ride("r3", BikeType.CLASSIC_BIKE, UserType.MEMBER, stationA, stationB,
                        LocalDateTime.of(2026, 4, 6, 12, 0),
                        LocalDateTime.of(2026, 4, 6, 12, 30))
        );
    }

    private Ride ride(
            String externalRideId,
            BikeType bikeType,
            UserType userType,
            Station startStation,
            Station endStation,
            LocalDateTime startedAt,
            LocalDateTime endedAt
    ) {
        Ride ride = new Ride();
        ride.setExternalRideId(externalRideId);
        ride.setBikeType(bikeType);
        ride.setUserType(userType);
        ride.setStartStation(startStation);
        ride.setEndStation(endStation);
        ride.setStartedAt(toDate(startedAt));
        ride.setEndedAt(toDate(endedAt));
        return ride;
    }

    private Station station(String name) {
        Station station = new Station();
        station.setName(name);
        station.setExternalStationId(name.toLowerCase());
        return station;
    }

    private Date toDate(LocalDateTime dateTime) {
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}
