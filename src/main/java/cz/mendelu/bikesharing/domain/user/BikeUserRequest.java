package cz.mendelu.bikesharing.domain.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class BikeUserRequest {

    @NotEmpty
    @Schema(description = "Keycloak Subject (ID) of the user.", example = "f:4c3d2e1b-...", required = true)
    private String keycloakId;

    @Schema(description = "First name of the user.", example = "John")
    private String firstName;
    
    @Schema(description = "Last name of the user.", example = "Doe")
    private String lastName;

    @Email
    @Schema(description = "Email of the user.", example = "john.doe@example.com")
    private String email;

    public void toUser(BikeUser user) {
        user.setKeycloakId(this.keycloakId);
        user.setFirstName(this.firstName);
        user.setLastName(this.lastName);
        user.setEmail(this.email);
    }
}
