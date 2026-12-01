package pe.edu.utp.techlabweb.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.techlabweb.exception.DuplicateResourceException;
import pe.edu.utp.techlabweb.model.Postre;
import pe.edu.utp.techlabweb.service.PostreService;

@Controller
public class PostreController {

    private final PostreService service;

    public PostreController(PostreService service) {
        this.service = service;
    }

    @GetMapping("/postres")
    public String listar(Model model) {
        List<Postre> postres = service.listar();
        model.addAttribute("mensaje", "¡Bienvenido! Hoy tenemos " + postres.size() + " postres artesanales");
        model.addAttribute("totalPostres", postres.size());
        model.addAttribute("postres", postres);
        if (!model.containsAttribute("postreForm")) {
            model.addAttribute("postreForm", new Postre());
        }
        return "postres";
    }

    @PostMapping("/postres/guardar")
    public String guardar(@ModelAttribute("postreForm") Postre postre, RedirectAttributes ra) {
        boolean esNuevo = postre.getId() == null;
        try {
            service.guardar(postre);
            ra.addFlashAttribute("ok", esNuevo ? "Postre creado correctamente" : "Postre actualizado correctamente");
        } catch (DuplicateResourceException ex) {
            ra.addFlashAttribute("ok", ex.getMessage());
            ra.addFlashAttribute("postreForm", postre);
        }
        return "redirect:/postres";
    }

    @GetMapping("/postres/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        List<Postre> postres = service.listar();
        Postre p = service.obtener(id);
        if (p == null) {
            return "redirect:/postres";
        }
        model.addAttribute("mensaje", "Editando postre");
        model.addAttribute("totalPostres", postres.size());
        model.addAttribute("postres", postres);
        model.addAttribute("postreForm", p);
        return "postres";
    }

    @PostMapping("/postres/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        service.eliminar(id);
        ra.addFlashAttribute("ok", "Postre eliminado");
        return "redirect:/postres";
    }
}
