package cz.mendelu.bikesharing.domain.defect;

import org.junit.jupiter.api.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

public class DefectServiceUnitTest {

    @Test
    public void testFixDefect() {
        // given
        Defect defect = new Defect();
        defect.setId(1L);
        defect.setDescription("Flat tire");
        defect.setFixed(false);

        DefectRepository repository = mock(DefectRepository.class);
        DefectService defectService = new DefectService(repository);

        // when
        defectService.fixDefect(defect);

        // then repository save was called
        verify(repository).save(defect);

        // then
        assertThat(defect.isFixed(), is(true));
    }
}
