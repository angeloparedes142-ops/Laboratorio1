package pe.edu.utp.techlab.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.exception.DuplicateCourseTitleException;
import pe.edu.utp.techlab.service.CourseService;

@Controller
@RequestMapping("/cursos")
public class CourseViewController {

    private final CourseService courseService;

    public CourseViewController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("cursos", courseService.listarTodos());
        return "cursos/lista";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        if (!model.containsAttribute("courseInputDto")) {
            model.addAttribute("courseInputDto", new CourseInputDto());
        }
        model.addAttribute("categorias", courseService.listarCategorias());
        model.addAttribute("esEdicion", false);
        return "cursos/formulario";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("courseInputDto") CourseInputDto dto,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categorias", courseService.listarCategorias());
            model.addAttribute("esEdicion", false);
            return "cursos/formulario";
        }

        try {
            CourseDto creado = courseService.crear(dto);
            redirectAttributes.addFlashAttribute("mensajeExito", "Curso creado exitosamente.");
            return "redirect:/cursos/" + creado.getId();
        } catch (DuplicateCourseTitleException ex) {
            bindingResult.rejectValue("titulo", "duplicate", ex.getMessage());
            model.addAttribute("categorias", courseService.listarCategorias());
            model.addAttribute("esEdicion", false);
            return "cursos/formulario";
        }
    }

    @GetMapping("/{id}")
    public String verDetalle(@PathVariable Long id, Model model) {
        model.addAttribute("curso", courseService.obtenerPorId(id));
        return "cursos/detalle";
    }

    @GetMapping("/{id}/editar")
    public String formularioEditar(@PathVariable Long id, Model model) {
        CourseDto curso = courseService.obtenerPorId(id);
        CourseInputDto dto = new CourseInputDto(curso.getTitulo(), curso.getHoras(), curso.getCategoriaId());
        model.addAttribute("courseInputDto", dto);
        model.addAttribute("cursoId", id);
        model.addAttribute("categorias", courseService.listarCategorias());
        model.addAttribute("esEdicion", true);
        return "cursos/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("courseInputDto") CourseInputDto dto,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("cursoId", id);
            model.addAttribute("categorias", courseService.listarCategorias());
            model.addAttribute("esEdicion", true);
            return "cursos/formulario";
        }

        try {
            courseService.actualizar(id, dto);
            redirectAttributes.addFlashAttribute("mensajeExito", "Curso actualizado correctamente.");
            return "redirect:/cursos/" + id;
        } catch (DuplicateCourseTitleException ex) {
            bindingResult.rejectValue("titulo", "duplicate", ex.getMessage());
            model.addAttribute("cursoId", id);
            model.addAttribute("categorias", courseService.listarCategorias());
            model.addAttribute("esEdicion", true);
            return "cursos/formulario";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Curso eliminado correctamente.");
        return "redirect:/cursos";
    }

    @GetMapping("/resumen")
    public String verResumen(Model model) {
        model.addAttribute("resumenCategorias", courseService.obtenerResumenPorCategoria());
        model.addAttribute("totalCursos", courseService.listarTodos().size());
        return "cursos/resumen";
    }
}
