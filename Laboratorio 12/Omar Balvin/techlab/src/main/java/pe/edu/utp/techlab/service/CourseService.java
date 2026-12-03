package pe.edu.utp.techlab.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlab.domain.Category;
import pe.edu.utp.techlab.domain.Course;
import pe.edu.utp.techlab.dto.CategoryDto;
import pe.edu.utp.techlab.dto.CategorySummaryDto;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.exception.CategoryNotFoundException;
import pe.edu.utp.techlab.exception.CourseNotFoundException;
import pe.edu.utp.techlab.exception.DuplicateCourseTitleException;
import pe.edu.utp.techlab.mapper.CourseMapper;
import pe.edu.utp.techlab.repository.CategoryRepository;
import pe.edu.utp.techlab.repository.CourseRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final CourseMapper courseMapper;

    public CourseService(CourseRepository courseRepository,
                         CategoryRepository categoryRepository,
                         CourseMapper courseMapper) {
        this.courseRepository = courseRepository;
        this.categoryRepository = categoryRepository;
        this.courseMapper = courseMapper;
    }

    public List<CourseDto> listarTodos() {
        return courseRepository.findAllWithCategory().stream()
                .map(courseMapper::toDto)
                .toList();
    }

    public CourseDto obtenerPorId(Long id) {
        return courseRepository.findByIdWithCategory(id)
                .map(courseMapper::toDto)
                .orElseThrow(() -> new CourseNotFoundException(id));
    }

    public List<CategoryDto> listarCategorias() {
        return categoryRepository.findAll().stream()
                .map(courseMapper::toCategoryDto)
                .toList();
    }

    public List<CategorySummaryDto> obtenerResumenPorCategoria() {
        return courseRepository.findCourseSummaryByCategory();
    }

    @Transactional
    public CourseDto crear(CourseInputDto dto) {
        if (courseRepository.existsByTitulo(dto.getTitulo())) {
            throw new DuplicateCourseTitleException(dto.getTitulo());
        }
        Category category = categoryRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new CategoryNotFoundException(dto.getCategoriaId()));

        Course course = new Course(null, dto.getTitulo(), dto.getHoras(), category);
        Course saved = courseRepository.save(course);
        return courseMapper.toDto(saved);
    }

    @Transactional
    public CourseDto actualizar(Long id, CourseInputDto dto) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));

        if (courseRepository.existsByTituloAndIdNot(dto.getTitulo(), id)) {
            throw new DuplicateCourseTitleException(dto.getTitulo());
        }

        Category category = categoryRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new CategoryNotFoundException(dto.getCategoriaId()));

        course.setTitulo(dto.getTitulo());
        course.setHoras(dto.getHoras());
        course.setCategory(category);

        return courseMapper.toDto(course);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new CourseNotFoundException(id);
        }
        courseRepository.deleteById(id);
    }
}
