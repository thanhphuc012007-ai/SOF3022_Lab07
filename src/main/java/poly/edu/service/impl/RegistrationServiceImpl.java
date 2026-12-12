package poly.edu.service.impl;

import org.springframework.stereotype.Service;
import poly.edu.entity.Registration;
import poly.edu.repository.RegistrationRepository;
import poly.edu.service.RegistrationService;
import java.util.List;
import java.util.Optional;

@Service
public class RegistrationServiceImpl implements RegistrationService {
    private final RegistrationRepository repository;

    public RegistrationServiceImpl(RegistrationRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Registration> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Registration> findById(Integer id) {
        return repository.findById(id);
    }

    @Override
    public Registration save(Registration registration) {
        return repository.save(registration);
    }

    @Override
    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
