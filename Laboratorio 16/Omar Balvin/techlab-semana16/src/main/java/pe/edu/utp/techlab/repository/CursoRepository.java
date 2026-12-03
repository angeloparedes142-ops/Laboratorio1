package pe.edu.utp.techlab.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.techlab.domain.Curso;

public interface CursoRepository extends JpaRepository<Curso, Long> {
    boolean existsByTituloIgnoreCase(String titulo);
    boolean existsByTituloIgnoreCaseAndIdNot(String titulo, Long id);
}
