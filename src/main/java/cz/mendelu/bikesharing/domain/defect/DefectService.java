package cz.mendelu.bikesharing.domain.defect;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DefectService {

    private final DefectRepository defectRepository;

    public DefectService(DefectRepository defectRepository) {
        this.defectRepository = defectRepository;
    }

    public List<Defect> getAllDefects() {
        List<Defect> defects = new ArrayList<>();
        defectRepository.findAll().forEach(defects::add);
        return defects;
    }

    public Optional<Defect> getDefect(Long id) {
        return defectRepository.findById(id);
    }

    public Defect createDefect(Defect defect) {
        return defectRepository.save(defect);
    }

    public void fixDefect(Defect defect) {
        defect.setFixed(true);
        defectRepository.save(defect);
    }

    public Defect updateDefect(Long id, String description) {
        Defect defect = defectRepository.findById(id).orElseThrow();
        defect.setDescription(description);
        return defectRepository.save(defect);
    }

    public void deleteDefect(Long id) {
        defectRepository.deleteById(id);
    }
}
