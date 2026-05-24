package cz.mendelu.bikesharing.domain.statistics;

import cz.mendelu.bikesharing.domain.statistics.StatisticsResponse.RouteStatistic;
import cz.mendelu.bikesharing.enums.UserType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.*;

public class StatisticsControllerUnitTest {

    @Test
    public void testGetStatistics_ReturnsServiceStatistics() {
        // given
        LocalDate from = LocalDate.of(2026, 4, 1);
        LocalDate to = LocalDate.of(2026, 4, 30);
        Statistics statistics = new Statistics();
        statistics.setTotalRides(100);

        StatisticsService statisticsService = mock(StatisticsService.class);
        when(statisticsService.getStatistics(from, to)).thenReturn(statistics);
        StatisticsController controller = new StatisticsController(statisticsService);

        // when
        var response = controller.getStatistics(from, to);

        // then
        assertThat(response.getContent().getTotalRides(), equalTo(100L));
    }

    @Test
    public void testGetRouteStatistics_ReturnsArrayResponse() {
        // given
        RouteStatistic route = new RouteStatistic("A", "B", 5);
        StatisticsService statisticsService = mock(StatisticsService.class);
        when(statisticsService.getRouteStatistics(null, null, 10, UserType.MEMBER))
                .thenReturn(List.of(route));
        StatisticsController controller = new StatisticsController(statisticsService);

        // when
        var response = controller.getRouteStatistics(null, null, 10, UserType.MEMBER);

        // then
        assertThat(response.getCount(), equalTo(1));
        assertThat(response.getItems().get(0), equalTo(route));
    }
}
