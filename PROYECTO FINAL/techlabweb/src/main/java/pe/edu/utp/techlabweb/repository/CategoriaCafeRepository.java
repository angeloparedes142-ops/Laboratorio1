package pe.edu.utp.techlabweb.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.techlabweb.model.CategoriaCafe;

public interface CategoriaCafeRepository extends JpaRepository<CategoriaCafe, Long> {
    List<CategoriaCafe> findAllByOrderByIdAsc();
}
