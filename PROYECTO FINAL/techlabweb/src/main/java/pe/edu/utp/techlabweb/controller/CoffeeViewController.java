package pe.edu.utp.techlabweb.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.techlabweb.dto.CoffeeDto;
import pe.edu.utp.techlabweb.dto.CoffeeInputDto;
import pe.edu.utp.techlabweb.exception.DuplicateResourceException;
import pe.edu.utp.techlabweb.exception.ResourceNotFoundException;
import pe.edu.utp.techlabweb.service.CoffeeService;

@Controller
@RequestMapping("/coffe")
public class CoffeeViewController {

    private final CoffeeService coffeeService;

    public CoffeeViewController(CoffeeService coffeeService) {
        this.coffeeService = coffeeService;
    }

    @GetMapping({"", "/"})
    public String listar(Model model) {
        model.addAttribute("calientes", coffeeService.buscarPorTipo("Caliente"));
        model.addAttribute("frias", coffeeService.buscarPorTipo("Frio"));
        model.addAttribute("todos", coffeeService.obtenerTodos());
        return "coffe";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("cafeForm", new CoffeeInputDto());
        model.addAttribute("categorias", coffeeService.listarCategorias());
        model.addAttribute("modoEdicion", false);
        return "coffe-form";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        CoffeeDto cafe = coffeeService.obtenerPorId(id);
        model.addAttribute("cafe", cafe);
        return "coffe-detalle";
    }

    @PostMapping({"", "/"})
    public String crear(@Valid @ModelAttribute("cafeForm") CoffeeInputDto cafeForm,
                        BindingResult result,
                        Model model,
                        RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("categorias", coffeeService.listarCategorias());
            model.addAttribute("modoEdicion", false);
            return "coffe-form";
        }
        try {
            CoffeeDto creado = coffeeService.crear(cafeForm);
            ra.addFlashAttribute("ok", "Bebida registrada correctamente: " + creado.nombre());
            return "redirect:/coffe/" + creado.id();
        } catch (DuplicateResourceException | ResourceNotFoundException ex) {
            model.addAttribute("errorNegocio", ex.getMessage());
            model.addAttribute("categorias", coffeeService.listarCategorias());
            model.addAttribute("modoEdicion", false);
            return "coffe-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String formularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("cafeId", id);
        model.addAttribute("cafeForm", coffeeService.obtenerParaEditar(id));
        model.addAttribute("categorias", coffeeService.listarCategorias());
        model.addAttribute("modoEdicion", true);
        return "coffe-form";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("cafeForm") CoffeeInputDto cafeForm,
                             BindingResult result,
                             Model model,
                             RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("cafeId", id);
            model.addAttribute("categorias", coffeeService.listarCategorias());
            model.addAttribute("modoEdicion", true);
            return "coffe-form";
        }
        try {
            CoffeeDto actualizado = coffeeService.actualizar(id, cafeForm);
            ra.addFlashAttribute("ok", "Bebida actualizada correctamente: " + actualizado.nombre());
            return "redirect:/coffe/" + actualizado.id();
        } catch (DuplicateResourceException | ResourceNotFoundException ex) {
            model.addAttribute("cafeId", id);
            model.addAttribute("errorNegocio", ex.getMessage());
            model.addAttribute("categorias", coffeeService.listarCategorias());
            model.addAttribute("modoEdicion", true);
            return "coffe-form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        coffeeService.eliminar(id);
        ra.addFlashAttribute("ok", "Bebida eliminada del menú.");
        return "redirect:/coffe";
    }
}
