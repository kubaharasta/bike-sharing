package cz.mendelu.bikesharing.domain.user;

import lombok.Data;

import java.util.UUID;

@Data
public class BikeUserResponse {

    private UUID id;
    private String keycloakId;
    private String firstName;
    private String lastName;
    private String email;

    public BikeUserResponse(BikeUser user) {
        this.id = user.getId();
        this.keycloakId = user.getKeycloakId();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.email = user.getEmail();
    }
}
