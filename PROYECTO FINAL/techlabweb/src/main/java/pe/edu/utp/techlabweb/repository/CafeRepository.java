package pe.edu.utp.techlabweb.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.techlabweb.model.Cafe;

public interface CafeRepository extends JpaRepository<Cafe, Long> {
    List<Cafe> findAllByOrderByIdAsc();
    List<Cafe> findByCategoriaNombreIgnoreCaseOrderByIdAsc(String categoriaNombre);
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
