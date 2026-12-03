package pe.edu.utp.techlab.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.techlab.domain.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
