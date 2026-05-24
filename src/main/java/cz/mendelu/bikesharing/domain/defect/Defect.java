package cz.mendelu.bikesharing.domain.defect;

import cz.mendelu.bikesharing.domain.ride.Ride;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Defect {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Ride ride;

    @NotEmpty
    private String description;

    private boolean isFixed;
}
