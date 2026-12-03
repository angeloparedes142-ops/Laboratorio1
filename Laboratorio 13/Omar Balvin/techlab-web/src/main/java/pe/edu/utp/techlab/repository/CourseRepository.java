package pe.edu.utp.techlab.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.techlab.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByTituloContainingIgnoreCase(String titulo);
}
