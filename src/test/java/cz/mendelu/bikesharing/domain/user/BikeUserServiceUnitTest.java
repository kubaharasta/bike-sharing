package cz.mendelu.bikesharing.domain.user;

import cz.mendelu.bikesharing.config.Principal;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

public class BikeUserServiceUnitTest {

    @Test
    public void testSyncUser_ExistingUser() {
        // given
        Principal principal = mock(Principal.class);
        when(principal.getId()).thenReturn("kc-123");

        BikeUser existingUser = new BikeUser();
        existingUser.setId(UUID.randomUUID());
        existingUser.setKeycloakId("kc-123");
        
        BikeUserRepository repository = mock(BikeUserRepository.class);
        when(repository.findByKeycloakId("kc-123")).thenReturn(Optional.of(existingUser));

        BikeUserService bikeUserService = new BikeUserService(repository);

        // when
        bikeUserService.syncUser(principal);

        // then findByKeycloakId was called
        verify(repository, times(1)).findByKeycloakId("kc-123");
        // and save was never called because user exists
        verify(repository, never()).save(any(BikeUser.class));
    }

    @Test
    public void testSyncUser_NewUser() {
        // given
        Principal principal = mock(Principal.class);
        when(principal.getId()).thenReturn("kc-999");
        when(principal.getFirstName()).thenReturn("New");
        when(principal.getLastName()).thenReturn("User");
        when(principal.getEmail()).thenReturn("new@mail.com");
        
        BikeUserRepository repository = mock(BikeUserRepository.class);
        when(repository.findByKeycloakId("kc-999")).thenReturn(Optional.empty());

        BikeUserService bikeUserService = new BikeUserService(repository);

        // when
        bikeUserService.syncUser(principal);

        // then user is saved with correct properties from principal
        verify(repository, times(1)).save(argThat(user -> 
            user.getKeycloakId().equals("kc-999") &&
            user.getFirstName().equals("New") &&
            user.getLastName().equals("User") &&
            user.getEmail().equals("new@mail.com")
        ));
    }

    @Test
    public void testSyncUser_NullPrincipalIgnored() {
        // given
        BikeUserRepository repository = mock(BikeUserRepository.class);
        BikeUserService bikeUserService = new BikeUserService(repository);

        // when
        bikeUserService.syncUser(null);

        // then
        verifyNoInteractions(repository);
    }

    @Test
    public void testGetAllUsers() {
        // given
        BikeUserRepository repository = mock(BikeUserRepository.class);
        BikeUser user = new BikeUser();
        when(repository.findAll()).thenReturn(List.of(user));
        BikeUserService bikeUserService = new BikeUserService(repository);

        // when
        List<BikeUser> users = bikeUserService.getAllUsers();

        // then
        assertThat(users, equalTo(List.of(user)));
    }

    @Test
    public void testGetUserById() {
        // given
        UUID id = UUID.randomUUID();
        BikeUser user = new BikeUser();
        BikeUserRepository repository = mock(BikeUserRepository.class);
        when(repository.findById(id)).thenReturn(Optional.of(user));
        BikeUserService bikeUserService = new BikeUserService(repository);

        // when
        Optional<BikeUser> foundUser = bikeUserService.getUserById(id);

        // then
        assertThat(foundUser.isPresent(), is(true));
        assertThat(foundUser.get(), equalTo(user));
    }

    @Test
    public void testCreateUser() {
        // given
        BikeUser user = new BikeUser();
        BikeUserRepository repository = mock(BikeUserRepository.class);
        when(repository.save(user)).thenReturn(user);
        BikeUserService bikeUserService = new BikeUserService(repository);

        // when
        BikeUser savedUser = bikeUserService.createUser(user);

        // then
        assertThat(savedUser, equalTo(user));
        verify(repository).save(user);
    }

    @Test
    public void testUpdateUser_SetsIdAndSaves() {
        // given
        UUID id = UUID.randomUUID();
        BikeUser user = new BikeUser();
        BikeUserRepository repository = mock(BikeUserRepository.class);
        when(repository.save(user)).thenReturn(user);
        BikeUserService bikeUserService = new BikeUserService(repository);

        // when
        BikeUser updatedUser = bikeUserService.updateUser(id, user);

        // then
        assertThat(updatedUser.getId(), equalTo(id));
        verify(repository).save(user);
    }

    @Test
    public void testDeleteUser() {
        // given
        UUID id = UUID.randomUUID();
        BikeUserRepository repository = mock(BikeUserRepository.class);
        BikeUserService bikeUserService = new BikeUserService(repository);

        // when
        bikeUserService.deleteUser(id);

        // then
        verify(repository).deleteById(id);
    }
}
