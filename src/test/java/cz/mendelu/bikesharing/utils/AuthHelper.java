package cz.mendelu.bikesharing.utils;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("test")
public class AuthHelper {

    public String login(String username, String password) {
        if ("admin-user".equals(username)) {
            return "admin-token";
        }
        return "user-token";
    }

    public String login(String username) {
        return login(username, "123");
    }
}
