package cz.mendelu.bikesharing.domain.user;

import cz.mendelu.bikesharing.config.PrincipalFactory;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class BikeUserControllerUnitTest {

    @Test
    public void testGetUsers_ReturnsMappedUsers() {
        // given
        BikeUserService userService = mock(BikeUserService.class);
        when(userService.getAllUsers()).thenReturn(List.of(user(UUID.randomUUID())));
        BikeUserController controller = new BikeUserController(userService, mock(PrincipalFactory.class));

        // when
        var response = controller.getUsers();

        // then
        assertThat(response.getCount(), equalTo(1));
    }

    @Test
    public void testGetUserById_WhenMissingThrowsNotFound() {
        // given
        UUID id = UUID.randomUUID();
        BikeUserService userService = mock(BikeUserService.class);
        when(userService.getUserById(id)).thenReturn(Optional.empty());
        BikeUserController controller = new BikeUserController(userService, mock(PrincipalFactory.class));

        // when + then
        assertThrows(NotFoundException.class, () -> controller.getUserById(id));
    }

    @Test
    public void testDeleteUser_DelegatesToService() {
        // given
        UUID id = UUID.randomUUID();
        BikeUserService userService = mock(BikeUserService.class);
        BikeUserController controller = new BikeUserController(userService, mock(PrincipalFactory.class));

        // when
        controller.deleteUser(id);

        // then
        verify(userService).deleteUser(id);
    }

    private BikeUser user(UUID id) {
        BikeUser user = new BikeUser();
        user.setId(id);
        user.setKeycloakId("kc-" + id);
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail("test@mail.com");
        return user;
    }
}
