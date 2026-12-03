package pe.edu.utp.techlab.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.service.CourseService;

@Controller
@RequestMapping("/cursos")
public class CourseViewController {

    private final CourseService service;

    public CourseViewController(CourseService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("cursos", service.buscar(q));
        model.addAttribute("q", q);
        return "cursos/lista";
    }

    @GetMapping("/resumen")
    public String resumen(Model model) {
        var cursos = service.buscar("");
        int totalHoras = cursos.stream().mapToInt(CourseDto::horas).sum();
        model.addAttribute("totalCursos", cursos.size());
        model.addAttribute("totalHoras", totalHoras);
        return "cursos/resumen";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("curso", service.obtenerPorId(id));
        return "cursos/detalle";
    }

    @GetMapping("/nuevo")
    public String nuevoFormulario(Model model) {
        model.addAttribute("cursoInput", new CourseInputDto());
        model.addAttribute("categorias", service.listarCategorias());
        model.addAttribute("modoEdicion", false);
        return "cursos/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("cursoInput") CourseInputDto input,
                        BindingResult result,
                        Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categorias", service.listarCategorias());
            model.addAttribute("modoEdicion", false);
            return "cursos/formulario";
        }
        CourseDto creado = service.crear(input);
        return "redirect:/cursos/" + creado.id();
    }

    @GetMapping("/{id}/editar")
    public String editarFormulario(@PathVariable Long id, Model model) {
        CourseDto curso = service.obtenerPorId(id);
        CourseInputDto input = new CourseInputDto(curso.titulo(), curso.horas(), curso.categoriaId());
        model.addAttribute("cursoId", id);
        model.addAttribute("cursoInput", input);
        model.addAttribute("categorias", service.listarCategorias());
        model.addAttribute("modoEdicion", true);
        return "cursos/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("cursoInput") CourseInputDto input,
                             BindingResult result,
                             Model model) {
        if (result.hasErrors()) {
            model.addAttribute("cursoId", id);
            model.addAttribute("categorias", service.listarCategorias());
            model.addAttribute("modoEdicion", true);
            return "cursos/formulario";
        }
        service.actualizar(id, input);
        return "redirect:/cursos/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return "redirect:/cursos";
    }
}
