package pe.edu.utp.techlab.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.service.CourseService;

@RestController
@RequestMapping("/api/v1/cursos")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @GetMapping
    public List<CourseDto> listar(@RequestParam(defaultValue = "") String q) {
        return service.buscar(q);
    }

    @GetMapping("/{id}")
    public CourseDto obtener(@PathVariable Long id) {
        return service.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<CourseDto> crear(@Valid @RequestBody CourseInputDto input) {
        CourseDto creado = service.crear(input);
        return ResponseEntity
                .created(URI.create("/api/v1/cursos/" + creado.id()))
                .body(creado);
    }

    @PutMapping("/{id}")
    public CourseDto actualizar(@PathVariable Long id, @Valid @RequestBody CourseInputDto input) {
        return service.actualizar(id, input);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
