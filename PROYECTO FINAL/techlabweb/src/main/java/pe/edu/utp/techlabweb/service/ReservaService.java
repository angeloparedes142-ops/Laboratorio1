package pe.edu.utp.techlabweb.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlabweb.dto.Reserva;
import pe.edu.utp.techlabweb.exception.ResourceNotFoundException;
import pe.edu.utp.techlabweb.model.ReservaEntity;
import pe.edu.utp.techlabweb.repository.ReservaRepository;

@Service
public class ReservaService {

    private final ReservaRepository repo;

    public ReservaService(ReservaRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Reserva> listar() {
        return repo.findAllByOrderByIdAsc().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public Reserva agregar(Reserva reserva) {
        ReservaEntity entity = new ReservaEntity();
        entity.setNombre(reserva.getNombre().trim());
        entity.setTelefono(reserva.getTelefono().trim());
        entity.setFecha(reserva.getFecha().trim());
        entity.setHora(reserva.getHora().trim());
        entity.setPersonas(reserva.getPersonas());
        entity.setOcasion(reserva.getOcasion());
        entity.setComentario(reserva.getComentario());
        return toDto(repo.save(entity));
    }

    @Transactional
    public Reserva guardar(Reserva reserva) {
        return agregar(reserva);
    }

    @Transactional
    public void eliminar(int index) {
        List<ReservaEntity> todas = repo.findAllByOrderByIdAsc();
        if (index >= 0 && index < todas.size()) {
            repo.delete(todas.get(index));
        }
    }

    @Transactional
    public void eliminarPorId(Long id) {
        if (!repo.existsById(id)) {
            throw new ResourceNotFoundException("Reservación no encontrada: " + id);
        }
        repo.deleteById(id);
    }

    private Reserva toDto(ReservaEntity e) {
        Reserva r = new Reserva();
        r.setId(e.getId());
        r.setNombre(e.getNombre());
        r.setTelefono(e.getTelefono());
        r.setFecha(e.getFecha());
        r.setHora(e.getHora());
        r.setPersonas(e.getPersonas());
        r.setOcasion(e.getOcasion());
        r.setComentario(e.getComentario());
        return r;
    }
}
