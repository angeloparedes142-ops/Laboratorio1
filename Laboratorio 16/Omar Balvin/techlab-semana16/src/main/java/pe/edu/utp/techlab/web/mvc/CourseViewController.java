package pe.edu.utp.techlab.web.mvc;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.service.CategoryNotFoundException;
import pe.edu.utp.techlab.service.CourseNotFoundException;
import pe.edu.utp.techlab.service.CourseService;
import pe.edu.utp.techlab.service.DuplicateCourseTitleException;

@Controller
public class CourseViewController {

    private final CourseService courseService;

    public CourseViewController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/cursos";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/cursos")
    public String listarCursos(Model model) {
        model.addAttribute("cursos", courseService.listarTodos());
        return "cursos/lista";
    }

    @GetMapping("/cursos/{id:[0-9]+}")
    public String detalleCurso(@PathVariable Long id, Model model) {
        try {
            model.addAttribute("curso", courseService.obtenerPorId(id));
            return "cursos/detalle";
        } catch (CourseNotFoundException ex) {
            return "redirect:/cursos?notfound";
        }
    }

    @GetMapping("/cursos/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        if (!model.containsAttribute("cursoForm")) {
            model.addAttribute("cursoForm", new CourseInputDto());
        }
        model.addAttribute("categorias", courseService.listarCategorias());
        return "cursos/formulario";
    }

    @PostMapping("/cursos")
    public String registrarCurso(
            @Valid @ModelAttribute("cursoForm") CourseInputDto cursoForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categorias", courseService.listarCategorias());
            return "cursos/formulario";
        }

        try {
            CourseDto creado = courseService.crear(cursoForm);
            redirectAttributes.addFlashAttribute("mensajeExito", "Curso registrado correctamente.");
            return "redirect:/cursos/" + creado.id();
        } catch (DuplicateCourseTitleException ex) {
            bindingResult.rejectValue("titulo", "duplicate", ex.getMessage());
            model.addAttribute("categorias", courseService.listarCategorias());
            return "cursos/formulario";
        } catch (CategoryNotFoundException ex) {
            bindingResult.rejectValue("categoriaId", "invalid", ex.getMessage());
            model.addAttribute("categorias", courseService.listarCategorias());
            return "cursos/formulario";
        }
    }
}
