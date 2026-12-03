package pe.edu.utp.techlab.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.edu.utp.techlab.domain.Usuario;
import pe.edu.utp.techlab.repository.UsuarioRepository;

@Component
@Profile("lab")
public class LabUserSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${techlab.seed.admin-username:admin}")
    private String adminUsername;

    @Value("${techlab.seed.admin-password:}")
    private String adminPassword;

    @Value("${techlab.seed.student-username:student}")
    private String studentUsername;

    @Value("${techlab.seed.student-password:}")
    private String studentPassword;

    public LabUserSeeder(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByUsername(adminUsername) && adminPassword != null && !adminPassword.isBlank()) {
            usuarioRepository.save(new Usuario(adminUsername, passwordEncoder.encode(adminPassword), "ADMIN"));
        }
        if (!usuarioRepository.existsByUsername(studentUsername) && studentPassword != null && !studentPassword.isBlank()) {
            usuarioRepository.save(new Usuario(studentUsername, passwordEncoder.encode(studentPassword), "USER"));
        }
    }
}
