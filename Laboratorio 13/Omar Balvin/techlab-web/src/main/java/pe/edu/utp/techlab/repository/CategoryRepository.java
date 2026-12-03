package pe.edu.utp.techlab.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.techlab.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
