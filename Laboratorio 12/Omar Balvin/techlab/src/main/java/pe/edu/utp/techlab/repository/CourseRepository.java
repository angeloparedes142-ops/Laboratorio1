package pe.edu.utp.techlab.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.utp.techlab.domain.Course;
import pe.edu.utp.techlab.dto.CategorySummaryDto;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByTitulo(String titulo);

    boolean existsByTituloAndIdNot(String titulo, Long id);

    @Query("SELECT c FROM Course c JOIN FETCH c.category WHERE c.id = :id")
    Optional<Course> findByIdWithCategory(Long id);

    @Query("SELECT c FROM Course c JOIN FETCH c.category ORDER BY c.id")
    List<Course> findAllWithCategory();

    @Query("SELECT new pe.edu.utp.techlab.dto.CategorySummaryDto(ca.nombre, COUNT(c)) " +
           "FROM Course c JOIN c.category ca GROUP BY ca.nombre ORDER BY ca.nombre")
    List<CategorySummaryDto> findCourseSummaryByCategory();
}
