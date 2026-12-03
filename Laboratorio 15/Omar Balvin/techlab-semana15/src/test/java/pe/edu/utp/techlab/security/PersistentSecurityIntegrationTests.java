package pe.edu.utp.techlab.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlab.security.model.UserAccount;
import pe.edu.utp.techlab.security.repository.UserAccountRepository;
import pe.edu.utp.techlab.security.service.TokenService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PersistentSecurityIntegrationTests {

    private static final String PASSWORD = "Prueba-persistente-14!";

    @Autowired private MockMvc mvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder passwords;
    @Autowired private TokenService tokens;

    private String admin;
    private String student;

    @BeforeEach
    void setup() {
        String id = UUID.randomUUID().toString().replace("-", "");
        admin = "admin_" + id;
        student = "student_" + id;

        users.save(new UserAccount(admin, passwords.encode(PASSWORD), true,
                Set.of("ROLE_USER", "ROLE_ADMIN")));
        users.save(new UserAccount(student, passwords.encode(PASSWORD), true,
                Set.of("ROLE_USER")));
        users.flush();
    }

    @Test
    void webDistinguishesUserAndAdminAndEnforcesCsrf() throws Exception {
        MockHttpSession userSession = (MockHttpSession) mvc.perform(post("/login")
                .with(csrf()).param("username", student)
                .param("password", PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cursos"))
                .andReturn().getRequest().getSession(false);

        mvc.perform(get("/cursos/nuevo").session(userSession))
                .andExpect(status().isForbidden());

        MockHttpSession adminSession = (MockHttpSession) mvc.perform(post("/login")
                .with(csrf()).param("username", admin)
                .param("password", PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cursos"))
                .andReturn().getRequest().getSession(false);

        mvc.perform(get("/cursos/nuevo").session(adminSession))
                .andExpect(status().isOk());

        // POST web sin CSRF falla con 403
        mvc.perform(post("/cursos").session(adminSession)
                .param("code", "WEB-999")
                .param("title", "Sin CSRF")
                .param("category", "Web")
                .param("credits", "3"))
                .andExpect(status().isForbidden());
    }

    // Reemplazo del caso de API de la semana 14 (Página 16 de la guía)
    @Test
    void apiRequiresBearerAndAdminForWrites() throws Exception {
        String userJwt = tokens.issue(student, PASSWORD).access_token();
        String adminJwt = tokens.issue(admin, PASSWORD).access_token();

        mvc.perform(get("/api/v1/cursos"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/v1/cursos")
                .header("Authorization", "Bearer " + userJwt))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/cursos")
                .header("Authorization", "Bearer " + adminJwt)
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}
