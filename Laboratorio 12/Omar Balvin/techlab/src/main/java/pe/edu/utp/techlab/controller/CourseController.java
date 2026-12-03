package pe.edu.utp.techlab.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.service.CourseService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cursos")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<List<CourseDto>> listar() {
        return ResponseEntity.ok(courseService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<CourseDto> crear(@Valid @RequestBody CourseInputDto dto) {
        CourseDto creado = courseService.crear(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.getId())
                .toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseDto> actualizar(@PathVariable Long id, @Valid @RequestBody CourseInputDto dto) {
        CourseDto actualizado = courseService.actualizar(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        courseService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
