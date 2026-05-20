package cz.mendelu.bikesharing.domain.defect;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DefectRepository extends JpaRepository<Defect, Long> {
}
