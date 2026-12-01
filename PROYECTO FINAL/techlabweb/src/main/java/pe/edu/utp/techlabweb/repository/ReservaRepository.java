package pe.edu.utp.techlabweb.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.techlabweb.model.ReservaEntity;

public interface ReservaRepository extends JpaRepository<ReservaEntity, Long> {
    List<ReservaEntity> findAllByOrderByIdAsc();
}
