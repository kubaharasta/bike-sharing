package cz.mendelu.bikesharing.domain.user;

import cz.mendelu.bikesharing.config.Principal;
import cz.mendelu.bikesharing.config.PrincipalFactory;
import cz.mendelu.bikesharing.utils.exceptions.NotFoundException;
import cz.mendelu.bikesharing.utils.response.ArrayResponse;
import cz.mendelu.bikesharing.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("users")
@Validated
@Tag(
        name = "Users",
        description = "Management of users. Only users with *ADMIN* role can access this endpoint."
)
public class BikeUserController {

    private final BikeUserService userService;
    private final PrincipalFactory principalFactory;

    @Autowired
    public BikeUserController(BikeUserService userService, PrincipalFactory principalFactory) {
        this.userService = userService;
        this.principalFactory = principalFactory;
    }

    @GetMapping(value = "", produces = "application/json")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Get all users",
            description = "Get all users in the system."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of users")
    })
    @Valid
    public ArrayResponse<BikeUserResponse> getUsers() {
        return ArrayResponse.of(
                userService.getAllUsers(),
                BikeUserResponse::new
        );
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Get user by ID",
            description = "Get user by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @Valid
    public ObjectResponse<BikeUserResponse> getUserById(@PathVariable UUID id) {
        BikeUser user = userService
                .getUserById(id)
                .orElseThrow(NotFoundException::new);
        return ObjectResponse.of(user, BikeUserResponse::new);
    }

    @PostMapping(value = "", produces = "application/json")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create user",
            description = "Create user."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created"),
    })
    @ResponseStatus(HttpStatus.CREATED)
    @Valid
    public ObjectResponse<BikeUserResponse> createUser(
            @RequestBody @Valid BikeUserRequest userRequest,
            @AuthenticationPrincipal Jwt jwt
    ) {
        // Obtain the current logged-in user
        Principal principal = principalFactory.of(jwt);
        System.out.println("Current user: "
                + principal.getUsername() + ", "
                + principal.getName() + ", "
                + principal.getEmail() + ", "
                + "with roles: "
                + principal.getRoles()
        );

        BikeUser user = new BikeUser();
        userRequest.toUser(user);

        userService.createUser(user);

        return ObjectResponse.of(user, BikeUserResponse::new);
    }

    @DeleteMapping(value = "/{id}", produces = "application/json")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Delete user by ID",
            description = "Delete user by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted"),
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
    }
}
