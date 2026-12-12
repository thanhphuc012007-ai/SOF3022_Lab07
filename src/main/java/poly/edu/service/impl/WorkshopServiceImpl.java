package poly.edu.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import poly.edu.entity.Workshop;
import poly.edu.repository.WorkshopRepository;
import poly.edu.repository.RegistrationRepository;
import poly.edu.service.WorkshopService;
import java.util.List;
import java.util.Optional;

@Service
public class WorkshopServiceImpl implements WorkshopService {
    private final WorkshopRepository workshopRepository;
    private final RegistrationRepository registrationRepository;

    public WorkshopServiceImpl(WorkshopRepository workshopRepository,
                               RegistrationRepository registrationRepository) {
        this.workshopRepository = workshopRepository;
        this.registrationRepository = registrationRepository;
    }

    @Override
    public List<Workshop> findAll() {
        return workshopRepository.findAll();
    }

    @Override
    public Optional<Workshop> findById(Integer id) {
        return workshopRepository.findById(id);
    }

    @Override
    public Workshop save(Workshop workshop) {
        return workshopRepository.save(workshop);
    }

    @Override
    public void delete(Integer id) {
        workshopRepository.deleteById(id);
    }

    @Override
    public Page<Workshop> findAll(Pageable pageable) {
        return workshopRepository.findAll(pageable);
    }

    @Override
    public boolean hasRegistrations(Integer id) {
        return registrationRepository.existsByWorkshop_Id(id);
    }
}
