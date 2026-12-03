package pe.edu.utp.techlab.course.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.edu.utp.techlab.course.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {

    interface CategoryCount {
        String getCategory();
        long getTotal();
    }

    @Query("SELECT c.category AS category, COUNT(c) AS total FROM Course c GROUP BY c.category ORDER BY c.category")
    List<CategoryCount> countByCategory();
}
