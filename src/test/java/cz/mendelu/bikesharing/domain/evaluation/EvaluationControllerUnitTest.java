package cz.mendelu.bikesharing.domain.evaluation;

import cz.mendelu.bikesharing.domain.ride.Ride;
import cz.mendelu.bikesharing.domain.ride.RideService;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;

import org.springframework.security.oauth2.jwt.Jwt;
import cz.mendelu.bikesharing.domain.user.BikeUser;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class EvaluationControllerUnitTest {

    private Jwt mockJwt() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("user-123");
        return jwt;
    }

    @Test
    public void testGetAllEvaluations_ReturnsMappedEvaluations() {
        // given
        EvaluationService evaluationService = mock(EvaluationService.class);
        when(evaluationService.getAllEvaluations()).thenReturn(List.of(evaluation(1L)));
        EvaluationController controller = new EvaluationController(evaluationService, mock(RideService.class));

        // when
        var response = controller.getAllEvaluations();

        // then
        assertThat(response.getCount(), equalTo(1));
        assertThat(response.getItems().get(0).getId(), equalTo(1L));
    }

    @Test
    public void testGetEvaluationById_WhenMissingThrowsNotFound() {
        // given
        EvaluationService evaluationService = mock(EvaluationService.class);
        when(evaluationService.getEvaluation(404L)).thenReturn(Optional.empty());
        EvaluationController controller = new EvaluationController(evaluationService, mock(RideService.class));

        // when + then
        assertThrows(NotFoundException.class, () -> controller.getEvaluationById(404L, mockJwt()));
    }

    @Test
    public void testDeleteEvaluation_WhenEvaluationExistsDeletes() {
        // given
        EvaluationService evaluationService = mock(EvaluationService.class);
        when(evaluationService.getEvaluation(1L)).thenReturn(Optional.of(evaluation(1L)));
        EvaluationController controller = new EvaluationController(evaluationService, mock(RideService.class));

        // when
        controller.deleteEvaluation(1L, mockJwt());

        // then
        verify(evaluationService).deleteEvaluation(1L);
    }

    private Evaluation evaluation(Long id) {
        BikeUser user = new BikeUser();
        user.setKeycloakId("user-123");
        Ride ride = new Ride();
        ride.setId(10L);
        ride.setUser(user);

        Evaluation evaluation = new Evaluation();
        evaluation.setId(id);
        evaluation.setRide(ride);
        evaluation.setRating(5);
        evaluation.setDescription("Great ride");
        return evaluation;
    }
}
