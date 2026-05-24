package cz.mendelu.bikesharing.domain.defect;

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

public class DefectControllerUnitTest {

    private Jwt mockJwt() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("user-123");
        return jwt;
    }


    @Test
    public void testGetAllDefects_ReturnsMappedDefects() {
        // given
        DefectService defectService = mock(DefectService.class);
        when(defectService.getAllDefects()).thenReturn(List.of(defect(1L)));
        DefectController controller = new DefectController(defectService, mock(RideService.class));

        // when
        var response = controller.getAllDefects();

        // then
        assertThat(response.getCount(), equalTo(1));
        assertThat(response.getItems().get(0).getId(), equalTo(1L));
    }

    @Test
    public void testFixDefect_WhenDefectExistsMarksItFixed() {
        // given
        Defect defect = defect(1L);
        DefectService defectService = mock(DefectService.class);
        when(defectService.getDefect(1L)).thenReturn(Optional.of(defect));
        DefectController controller = new DefectController(defectService, mock(RideService.class));

        // when
        controller.fixDefect(1L, mockJwt());

        // then
        verify(defectService).fixDefect(defect);
    }

    @Test
    public void testDeleteDefect_WhenMissingThrowsNotFound() {
        // given
        DefectService defectService = mock(DefectService.class);
        when(defectService.getDefect(404L)).thenReturn(Optional.empty());
        DefectController controller = new DefectController(defectService, mock(RideService.class));

        // when + then
        assertThrows(NotFoundException.class, () -> controller.deleteDefect(404L, mockJwt()));
    }

    private Defect defect(Long id) {
        BikeUser user = new BikeUser();
        user.setKeycloakId("user-123");
        Ride ride = new Ride();
        ride.setId(10L);
        ride.setUser(user);

        Defect defect = new Defect();
        defect.setId(id);
        defect.setRide(ride);
        defect.setDescription("Broken brake");
        defect.setFixed(false);
        return defect;
    }
}
