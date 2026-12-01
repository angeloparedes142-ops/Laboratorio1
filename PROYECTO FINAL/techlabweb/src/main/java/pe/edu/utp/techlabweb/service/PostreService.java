package pe.edu.utp.techlabweb.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlabweb.dto.PostreDto;
import pe.edu.utp.techlabweb.dto.PostreInputDto;
import pe.edu.utp.techlabweb.exception.DuplicateResourceException;
import pe.edu.utp.techlabweb.exception.ResourceNotFoundException;
import pe.edu.utp.techlabweb.model.Postre;
import pe.edu.utp.techlabweb.repository.PostreRepository;

@Service
public class PostreService {

    private final PostreRepository repo;

    public PostreService(PostreRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Postre> listar() {
        return repo.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public List<PostreDto> listarDtos() {
        return repo.findAllByOrderByIdAsc().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Postre obtener(Long id) {
        return repo.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public PostreDto obtenerDto(Long id) {
        Postre p = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Postre no encontrado: " + id));
        return toDto(p);
    }

    @Transactional
    public Postre guardar(Postre p) {
        String nombre = p.getNombre() == null ? "" : p.getNombre().trim();
        p.setNombre(nombre);
        if (p.getId() == null) {
            if (repo.existsByNombreIgnoreCase(nombre)) {
                throw new DuplicateResourceException("Ya existe un postre con el nombre: " + nombre);
            }
        } else {
            if (repo.existsByNombreIgnoreCaseAndIdNot(nombre, p.getId())) {
                throw new DuplicateResourceException("Ya existe otro postre con el nombre: " + nombre);
            }
        }
        if (p.getImagen() == null || p.getImagen().isBlank()) {
            p.setImagen("cheesecake.jpg");
        }
        if (p.getDisponibilidad() == null || p.getDisponibilidad().isBlank()) {
            p.setDisponibilidad("Disponible");
        }
        return repo.save(p);
    }

    @Transactional
    public PostreDto crear(PostreInputDto input) {
        Postre p = new Postre();
        aplicar(p, input);
        return toDto(guardar(p));
    }

    @Transactional
    public PostreDto actualizar(Long id, PostreInputDto input) {
        Postre p = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Postre no encontrado: " + id));
        aplicar(p, input);
        return toDto(guardar(p));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repo.existsById(id)) {
            throw new ResourceNotFoundException("Postre no encontrado: " + id);
        }
        repo.deleteById(id);
    }

    private void aplicar(Postre p, PostreInputDto input) {
        p.setNombre(input.getNombre().trim());
        p.setDescripcion(input.getDescripcion());
        p.setPrecio(input.getPrecio());
        p.setImagen(input.getImagen());
        p.setIngredientes(input.getIngredientes());
        p.setCalorias(input.getCalorias());
        p.setTamano(input.getTamano());
        p.setDisponibilidad(input.getDisponibilidad());
    }

    private PostreDto toDto(Postre p) {
        return new PostreDto(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getImagen(),
                p.getIngredientes(),
                p.getCalorias(),
                p.getTamano(),
                p.getDisponibilidad()
        );
    }
}
