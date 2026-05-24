package cz.mendelu.bikesharing.domain.ride;

import cz.mendelu.bikesharing.domain.defect.Defect;
import cz.mendelu.bikesharing.domain.evaluation.Evaluation;
import cz.mendelu.bikesharing.domain.station.Station;
import cz.mendelu.bikesharing.domain.user.BikeUser;
import cz.mendelu.bikesharing.enums.BikeType;
import cz.mendelu.bikesharing.enums.UserType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Ride {

    @Id
    @SequenceGenerator(
            name = "ride_seq",
            sequenceName = "ride_sequence",
            allocationSize = 5000
    )
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ride_seq")
    private Long id;

    @NotNull
    @NotEmpty
    private String externalRideId;

    @NotNull
    @Enumerated(EnumType.STRING)
    private BikeType bikeType;

    @NotNull
    private Date startedAt;

    @NotNull
    private Date endedAt;

    @ManyToOne
    private Station startStation;

    @ManyToOne
    private Station endStation;

    private double startLat;
    private double startLng;
    private double endLat;
    private double endLng;

    @NotNull
    @Enumerated(EnumType.STRING)
    private UserType userType;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private BikeUser user;

    @OneToMany(mappedBy = "ride", cascade = CascadeType.ALL)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Set<Defect> defects = new HashSet<>();

    @OneToOne(mappedBy = "ride", cascade = CascadeType.ALL)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Evaluation evaluation = null;

}
