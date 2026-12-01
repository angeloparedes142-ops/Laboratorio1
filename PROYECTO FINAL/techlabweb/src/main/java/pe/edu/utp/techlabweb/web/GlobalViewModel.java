package pe.edu.utp.techlabweb.web;

import java.util.ArrayList;
import java.util.List;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalViewModel {

    @ModelAttribute("security")
    public SecurityView security(Authentication authentication) {
        boolean authenticated = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
        if (!authenticated) {
            return SecurityView.anonymous();
        }
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean user = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        List<String> labels = new ArrayList<>();
        if (admin) {
            labels.add("Administrador");
        }
        if (user) {
            labels.add("Estudiante");
        }
        return new SecurityView(true, authentication.getName(), admin, List.copyOf(labels));
    }
}
