package pe.edu.utp.techlab.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.edu.utp.techlab.course.dto.CourseRequest;
import pe.edu.utp.techlab.course.service.CourseService;

@Controller
@RequestMapping("/cursos")
public class CourseWebController {

    private final CourseService service;

    public CourseWebController(CourseService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("cursos", service.findAll());
        return "cursos/lista";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("curso", service.findById(id));
        return "cursos/detalle";
    }

    @GetMapping("/nuevo")
    public String createForm(Model model) {
        model.addAttribute("cursoForm", new CourseRequest("", "", "", 3));
        return "cursos/formulario";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("cursoForm") CourseRequest form, BindingResult result) {
        if (result.hasErrors()) {
            return "cursos/formulario";
        }
        service.create(form);
        return "redirect:/cursos";
    }

    @GetMapping("/{id}/editar")
    public String editForm(@PathVariable Long id, Model model) {
        var c = service.findById(id);
        model.addAttribute("cursoId", id);
        model.addAttribute("cursoForm", new CourseRequest(c.code(), c.title(), c.category(), c.credits()));
        return "cursos/formulario";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("cursoForm") CourseRequest form, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("cursoId", id);
            return "cursos/formulario";
        }
        service.update(id, form);
        return "redirect:/cursos";
    }

    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/cursos";
    }
}
