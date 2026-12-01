package pe.edu.utp.techlabweb.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.techlabweb.model.Postre;

public interface PostreRepository extends JpaRepository<Postre, Long> {
    List<Postre> findAllByOrderByIdAsc();
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
