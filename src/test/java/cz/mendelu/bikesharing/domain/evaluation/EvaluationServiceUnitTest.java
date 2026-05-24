package cz.mendelu.bikesharing.domain.evaluation;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EvaluationServiceUnitTest {

    @Test
    public void testGetAllEvaluationsReturnsRepositoryContent() {
        Evaluation first = evaluation(1L, 5);
        Evaluation second = evaluation(2L, 3);
        EvaluationRepository repository = mock(EvaluationRepository.class);
        when(repository.findAll()).thenReturn(List.of(first, second));

        EvaluationService service = new EvaluationService(repository);

        assertThat(service.getAllEvaluations(), contains(first, second));
    }

    @Test
    public void testGetEvaluationReturnsOptionalFromRepository() {
        Evaluation evaluation = evaluation(1L, 5);
        EvaluationRepository repository = mock(EvaluationRepository.class);
        when(repository.findById(1L)).thenReturn(Optional.of(evaluation));

        EvaluationService service = new EvaluationService(repository);

        assertThat(service.getEvaluation(1L), is(Optional.of(evaluation)));
    }

    @Test
    public void testCreateEvaluationDelegatesToRepository() {
        Evaluation evaluation = evaluation(null, 4);
        EvaluationRepository repository = mock(EvaluationRepository.class);
        when(repository.save(evaluation)).thenReturn(evaluation);

        EvaluationService service = new EvaluationService(repository);

        assertThat(service.createEvaluation(evaluation), is(evaluation));
        verify(repository).save(evaluation);
    }

    @Test
    public void testDeleteEvaluationDelegatesToRepository() {
        EvaluationRepository repository = mock(EvaluationRepository.class);
        EvaluationService service = new EvaluationService(repository);

        service.deleteEvaluation(1L);

        verify(repository).deleteById(1L);
    }

    private Evaluation evaluation(Long id, int rating) {
        Evaluation evaluation = new Evaluation();
        evaluation.setId(id);
        evaluation.setRating(rating);
        evaluation.setDescription("Test evaluation");
        return evaluation;
    }
}
