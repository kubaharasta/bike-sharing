package cz.mendelu.bikesharing.domain.evaluation;

import cz.mendelu.bikesharing.domain.ride.Ride;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Ride ride;

    private int rating;

    private String description;
}
