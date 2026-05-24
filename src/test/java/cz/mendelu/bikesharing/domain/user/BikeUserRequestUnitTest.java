package cz.mendelu.bikesharing.domain.user;

import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class BikeUserRequestUnitTest {

    @Test
    public void testToUserMapsFields() {
        BikeUserRequest request = new BikeUserRequest();
        request.setKeycloakId("kc-123");
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john@example.com");

        BikeUser user = new BikeUser();
        request.toUser(user);

        assertThat(user.getKeycloakId(), is("kc-123"));
        assertThat(user.getFirstName(), is("John"));
        assertThat(user.getLastName(), is("Doe"));
        assertThat(user.getEmail(), is("john@example.com"));
    }
}
