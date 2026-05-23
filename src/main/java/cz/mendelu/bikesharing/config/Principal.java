package cz.mendelu.bikesharing.config;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Principal {
    private String id; // Keycloak ID
    private String username; // preferred_username
    private String email;
    private String name; // given_name + family_name
    private String firstName; // given_name
    private String lastName; // family_name
    private List<String> roles;

    PricingPlan pricingPlan;
}
