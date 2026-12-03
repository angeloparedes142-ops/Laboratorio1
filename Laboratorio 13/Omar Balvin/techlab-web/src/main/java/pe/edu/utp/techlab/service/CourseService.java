package pe.edu.utp.techlab.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlab.dto.CategoryDto;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.exception.ResourceNotFoundException;
import pe.edu.utp.techlab.model.Category;
import pe.edu.utp.techlab.model.Course;
import pe.edu.utp.techlab.repository.CategoryRepository;
import pe.edu.utp.techlab.repository.CourseRepository;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;

    public CourseService(CourseRepository courseRepository, CategoryRepository categoryRepository) {
        this.courseRepository = courseRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseDto> buscar(String query) {
        List<Course> courses = (query == null || query.isBlank())
                ? courseRepository.findAll()
                : courseRepository.findByTituloContainingIgnoreCase(query.trim());
        return courses.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CourseDto obtenerPorId(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con ID: " + id));
        return toDto(course);
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listarCategorias() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryDto(c.getId(), c.getNombre()))
                .toList();
    }

    @Transactional
    public CourseDto crear(CourseInputDto input) {
        Category category = categoryRepository.findById(input.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + input.getCategoriaId()));
        Course course = new Course();
        course.setTitulo(input.getTitulo());
        course.setHoras(input.getHoras());
        course.setCategory(category);
        return toDto(courseRepository.save(course));
    }

    @Transactional
    public CourseDto actualizar(Long id, CourseInputDto input) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con ID: " + id));
        Category category = categoryRepository.findById(input.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + input.getCategoriaId()));
        course.setTitulo(input.getTitulo());
        course.setHoras(input.getHoras());
        course.setCategory(category);
        return toDto(courseRepository.save(course));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Curso no encontrado con ID: " + id);
        }
        courseRepository.deleteById(id);
    }

    private CourseDto toDto(Course c) {
        return new CourseDto(
                c.getId(),
                c.getTitulo(),
                c.getHoras(),
                c.getCategory().getId(),
                c.getCategory().getNombre()
        );
    }
}
