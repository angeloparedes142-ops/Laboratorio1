package pe.edu.utp.techlab.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthWebController {

    @GetMapping("/")
    public String home() {
        return "redirect:/cursos";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
