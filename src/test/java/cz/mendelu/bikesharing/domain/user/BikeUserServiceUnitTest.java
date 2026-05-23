package cz.mendelu.bikesharing.domain.user;

import cz.mendelu.bikesharing.config.Principal;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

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
}
