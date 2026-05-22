package cz.mendelu.bikesharing.domain.user;

import cz.mendelu.bikesharing.domain.ride.Ride;
import cz.mendelu.bikesharing.domain.station.Station;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BikeUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String keycloakId;

    private String firstName;
    private String lastName;
    private String email;

    @OneToMany(mappedBy = "user")
    @Builder.Default
    private List<Ride> rides = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "user_favorite_station",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "station_id")
    )
    @Builder.Default
    private Set<Station> favoriteStations = new HashSet<>();
}
