package pe.edu.utp.techlab.mapper;

import org.springframework.stereotype.Component;
import pe.edu.utp.techlab.domain.Category;
import pe.edu.utp.techlab.domain.Course;
import pe.edu.utp.techlab.dto.CategoryDto;
import pe.edu.utp.techlab.dto.CourseDto;

@Component
public class CourseMapper {

    public CourseDto toDto(Course course) {
        if (course == null) return null;
        return new CourseDto(
            course.getId(),
            course.getTitulo(),
            course.getHoras(),
            course.getCategory() != null ? course.getCategory().getId() : null,
            course.getCategory() != null ? course.getCategory().getNombre() : null
        );
    }

    public CategoryDto toCategoryDto(Category category) {
        if (category == null) return null;
        return new CategoryDto(category.getId(), category.getNombre());
    }
}
