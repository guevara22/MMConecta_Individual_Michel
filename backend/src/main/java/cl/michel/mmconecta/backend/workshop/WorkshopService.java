package cl.michel.mmconecta.backend.workshop;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WorkshopService {
    private final WorkshopRepository repository;

    public WorkshopService(WorkshopRepository repository) {
        this.repository = repository;
    }

    public List<Workshop> findAll() {
        return repository.findAll();
    }

    public Workshop findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Taller no encontrado"));
    }

    public Workshop create(WorkshopRequest request) {
        return repository.save(new Workshop(request.title(), request.category(), request.description()));
    }

    @Transactional
    public Workshop update(Long id, WorkshopRequest request) {
        Workshop workshop = findById(id);
        workshop.update(request.title(), request.category(), request.description());
        return workshop;
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
