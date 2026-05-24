package cz.mendelu.bikesharing.domain.defect;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

public class DefectServiceUnitTest {

    @Test
    public void testGetAllDefectsReturnsRepositoryContent() {
        Defect first = defect(1L, "Flat tire", false);
        Defect second = defect(2L, "Broken light", true);
        DefectRepository repository = mock(DefectRepository.class);
        when(repository.findAll()).thenReturn(List.of(first, second));

        DefectService defectService = new DefectService(repository);

        assertThat(defectService.getAllDefects(), contains(first, second));
    }

    @Test
    public void testGetDefectReturnsOptionalFromRepository() {
        Defect defect = defect(1L, "Flat tire", false);
        DefectRepository repository = mock(DefectRepository.class);
        when(repository.findById(1L)).thenReturn(Optional.of(defect));

        DefectService defectService = new DefectService(repository);

        assertThat(defectService.getDefect(1L), is(Optional.of(defect)));
    }

    @Test
    public void testCreateDefectDelegatesToRepository() {
        Defect defect = defect(null, "Flat tire", false);
        DefectRepository repository = mock(DefectRepository.class);
        when(repository.save(defect)).thenReturn(defect);

        DefectService defectService = new DefectService(repository);

        assertThat(defectService.createDefect(defect), is(defect));
        verify(repository).save(defect);
    }

    @Test
    public void testFixDefect() {
        // given
        Defect defect = defect(1L, "Flat tire", false);

        DefectRepository repository = mock(DefectRepository.class);
        DefectService defectService = new DefectService(repository);

        // when
        defectService.fixDefect(defect);

        // then repository save was called
        verify(repository).save(defect);

        // then
        assertThat(defect.isFixed(), is(true));
    }

    @Test
    public void testDeleteDefectDelegatesToRepository() {
        DefectRepository repository = mock(DefectRepository.class);
        DefectService defectService = new DefectService(repository);

        defectService.deleteDefect(1L);

        verify(repository).deleteById(1L);
    }

    private Defect defect(Long id, String description, boolean fixed) {
        Defect defect = new Defect();
        defect.setId(id);
        defect.setDescription(description);
        defect.setFixed(fixed);
        return defect;
    }
}
