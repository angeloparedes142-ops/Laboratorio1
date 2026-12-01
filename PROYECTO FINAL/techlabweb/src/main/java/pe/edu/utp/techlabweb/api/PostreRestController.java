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
import pe.edu.utp.techlabweb.dto.PostreDto;
import pe.edu.utp.techlabweb.dto.PostreInputDto;
import pe.edu.utp.techlabweb.service.PostreService;

@RestController
@RequestMapping("/api/v1/postres")
public class PostreRestController {

    private final PostreService postreService;

    public PostreRestController(PostreService postreService) {
        this.postreService = postreService;
    }

    @GetMapping
    public List<PostreDto> listar() {
        return postreService.listarDtos();
    }

    @GetMapping("/{id}")
    public PostreDto obtener(@PathVariable Long id) {
        return postreService.obtenerDto(id);
    }

    @PostMapping
    public ResponseEntity<PostreDto> crear(@Valid @RequestBody PostreInputDto input) {
        PostreDto creado = postreService.crear(input);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    public PostreDto actualizar(@PathVariable Long id, @Valid @RequestBody PostreInputDto input) {
        return postreService.actualizar(id, input);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        postreService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
