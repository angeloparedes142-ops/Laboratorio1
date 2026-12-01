package pe.edu.utp.techlabweb.api;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.utp.techlabweb.dto.CoffeeDto;
import pe.edu.utp.techlabweb.dto.CoffeeInputDto;
import pe.edu.utp.techlabweb.service.CoffeeService;

@RestController
@RequestMapping("/api/v1/cafes")
public class CoffeeRestController {

    private final CoffeeService coffeeService;

    public CoffeeRestController(CoffeeService coffeeService) {
        this.coffeeService = coffeeService;
    }

    @GetMapping
    public List<CoffeeDto> listar() {
        return coffeeService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public CoffeeDto obtener(@PathVariable Long id) {
        return coffeeService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<CoffeeDto> crear(@Valid @RequestBody CoffeeInputDto input) {
        CoffeeDto creado = coffeeService.crear(input);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    public CoffeeDto actualizar(@PathVariable Long id, @Valid @RequestBody CoffeeInputDto input) {
        return coffeeService.actualizar(id, input);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        coffeeService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
