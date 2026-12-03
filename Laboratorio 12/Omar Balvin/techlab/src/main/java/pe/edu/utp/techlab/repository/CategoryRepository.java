package pe.edu.utp.techlab.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.techlab.domain.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
