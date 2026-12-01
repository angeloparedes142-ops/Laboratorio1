package pe.edu.utp.techlabweb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.edu.utp.techlabweb.dto.Reserva;
import pe.edu.utp.techlabweb.service.CoffeeService;
import pe.edu.utp.techlabweb.service.PostreService;
import pe.edu.utp.techlabweb.service.ReservaService;

@Controller
public class PortalController {

    private final CoffeeService coffeeService;
    private final PostreService postreService;
    private final ReservaService reservaService;

    public PortalController(CoffeeService coffeeService,
                            PostreService postreService,
                            ReservaService reservaService) {
        this.coffeeService = coffeeService;
        this.postreService = postreService;
        this.reservaService = reservaService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalCafes", coffeeService.obtenerTodos().size());
        model.addAttribute("totalPostres", postreService.listar().size());
        return "index";
    }

    @GetMapping("/pedidos")
    public String pedidos() {
        return "pedidos";
    }

    @GetMapping("/reservaciones")
    public String reservaciones(Model model) {
        if (!model.containsAttribute("reserva")) {
            model.addAttribute("reserva", new Reserva());
        }
        model.addAttribute("reservas", reservaService.listar());
        return "reservaciones";
    }

    @GetMapping("/usuario")
    public String usuario() {
        return "usuario";
    }

    @GetMapping("/promociones")
    public String promociones() {
        return "promociones";
    }
}
