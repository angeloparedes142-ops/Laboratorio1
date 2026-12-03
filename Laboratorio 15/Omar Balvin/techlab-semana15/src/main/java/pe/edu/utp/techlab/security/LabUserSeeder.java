package pe.edu.utp.techlab.security;

import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.edu.utp.techlab.security.model.UserAccount;
import pe.edu.utp.techlab.security.repository.UserAccountRepository;

@Component
@Profile("lab")
public class LabUserSeeder implements CommandLineRunner {

    private final UserAccountRepository users;
    private final PasswordEncoder encoder;
    private final String studentUser;
    private final String studentPass;
    private final String adminUser;
    private final String adminPass;

    public LabUserSeeder(
            UserAccountRepository users,
            PasswordEncoder encoder,
            @Value("${TECHLAB_LAB_USER:estudiante}") String studentUser,
            @Value("${TECHLAB_LAB_USER_PASS:Estudiante-15!}") String studentPass,
            @Value("${TECHLAB_LAB_ADMIN:administrador}") String adminUser,
            @Value("${TECHLAB_LAB_ADMIN_PASS:Admin-15!}") String adminPass) {
        this.users = users;
        this.encoder = encoder;
        this.studentUser = studentUser;
        this.studentPass = studentPass;
        this.adminUser = adminUser;
        this.adminPass = adminPass;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByUsername(studentUser)) {
            users.save(new UserAccount(
                    studentUser,
                    encoder.encode(studentPass),
                    true,
                    Set.of("ROLE_USER")));
        }
        if (!users.existsByUsername(adminUser)) {
            users.save(new UserAccount(
                    adminUser,
                    encoder.encode(adminPass),
                    true,
                    Set.of("ROLE_USER", "ROLE_ADMIN")));
        }
    }
}
