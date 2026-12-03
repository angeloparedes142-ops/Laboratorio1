package pe.edu.utp.techlab.course.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.utp.techlab.course.dto.CourseRequest;
import pe.edu.utp.techlab.course.dto.CourseResponse;
import pe.edu.utp.techlab.course.dto.CourseSummaryResponse;
import pe.edu.utp.techlab.course.model.Course;
import pe.edu.utp.techlab.course.repository.CourseRepository;

@Service
public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findAll() {
        return repository.findAll().stream()
                .map(CourseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse findById(Long id) {
        return repository.findById(id)
                .map(CourseResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso no encontrado"));
    }

    @Transactional
    public CourseResponse create(CourseRequest req) {
        Course course = new Course(req.code().trim(), req.title().trim(), req.category().trim(), req.credits());
        return CourseResponse.from(repository.save(course));
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest req) {
        Course course = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso no encontrado"));
        course.setCode(req.code().trim());
        course.setTitle(req.title().trim());
        course.setCategory(req.category().trim());
        course.setCredits(req.credits());
        return CourseResponse.from(repository.save(course));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso no encontrado");
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public CourseSummaryResponse getSummary() {
        long total = repository.count();
        Map<String, Long> byCategory = new LinkedHashMap<>();
        for (CourseRepository.CategoryCount row : repository.countByCategory()) {
            byCategory.put(row.getCategory(), row.getTotal());
        }
        return new CourseSummaryResponse(total, byCategory);
    }
}
