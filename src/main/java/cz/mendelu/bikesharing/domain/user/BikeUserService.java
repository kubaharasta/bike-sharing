package cz.mendelu.bikesharing.domain.user;

import cz.mendelu.bikesharing.config.Principal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BikeUserService {

    private final BikeUserRepository bikeUserRepository;

    @Transactional
    public void syncUser(Principal principal) {
        if (principal == null || principal.getId() == null) {
            return;
        }

        Optional<BikeUser> existingUser = bikeUserRepository.findByKeycloakId(principal.getId());

        if (existingUser.isEmpty()) {
            BikeUser newUser = BikeUser.builder()
                    .keycloakId(principal.getId())
                    .firstName(principal.getFirstName())
                    .lastName(principal.getLastName())
                    .email(principal.getEmail())
                    .build();

            createUser(newUser);
            log.info("Created new user in local DB synced from Keycloak: {}", principal.getId());
        }
    }

    public List<BikeUser> getAllUsers() {
        return bikeUserRepository.findAll();
    }

    public Optional<BikeUser> findByKeycloakId(String keycloakId) {
        return bikeUserRepository.findByKeycloakId(keycloakId);
    }

    public Optional<BikeUser> getUserById(UUID id) {
        return bikeUserRepository.findById(id);
    }

    public BikeUser createUser(BikeUser user) {
        return bikeUserRepository.save(user);
    }

    public BikeUser updateUser(UUID id, BikeUser user) {
        user.setId(id);
        return bikeUserRepository.save(user);
    }

    public void deleteUser(UUID id) {
        bikeUserRepository.deleteById(id);
    }
}
