package pe.edu.utp.techlab.web;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalViewModel {

    @ModelAttribute("currentUsername")
    public String currentUsername(Authentication auth) {
        return (auth != null && auth.isAuthenticated()) ? auth.getName() : null;
    }
}
