package pe.edu.utp.techlab.security;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlab.domain.Usuario;
import pe.edu.utp.techlab.repository.UsuarioRepository;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class JwtSecurityIntegrationTests {

    private static final String PASSWORD = "TestPassword123!";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String admin;
    private String student;

    @DynamicPropertySource
    static void configureTestDatabase(DynamicPropertyRegistry registry) {
        String testUrl = System.getenv("TECHLAB_TEST_DB_URL");
        if (testUrl != null && !testUrl.isBlank()) {
            registry.add("spring.datasource.url", () -> testUrl);
        }
    }

    @BeforeEach
    void prepare() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        admin = "admin_" + suffix;
        student = "student_" + suffix;

        usuarioRepository.save(new Usuario(admin, passwordEncoder.encode(PASSWORD), "ADMIN"));
        usuarioRepository.save(new Usuario(student, passwordEncoder.encode(PASSWORD), "USER"));
    }

    private String bearer(String username) throws Exception {
        String body = """
                {"username": "%s", "password": "%s"}
                """.formatted(username, PASSWORD);
        MvcResult login = mvc.perform(post("/api/v1/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isString())
                .andReturn();
        String jwt = JsonPath.read(login.getResponse().getContentAsString(), "$.access_token");
        return "Bearer " + jwt;
    }

    private String bearerAdminDesdeHttp() throws Exception {
        String body = """
                {"username": "%s", "password": "%s"}
                """.formatted(admin, PASSWORD);
        MvcResult login = mvc.perform(post("/api/v1/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isString())
                .andReturn();
        String jwt = JsonPath.read(login.getResponse().getContentAsString(), "$.access_token");
        return "Bearer " + jwt;
    }

    private String cursoJson(String titulo, int horas) {
        return """
                {"titulo":"%s", "horas": %d, "categoriaId":2}
                """.formatted(titulo, horas);
    }

    @Test
    void apiSinTokenYValidacionCuerpoVacio() throws Exception {
        mvc.perform(get("/api/v1/cursos"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/v1/cursos")
                        .header("Authorization", bearerAdminDesdeHttp())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void webRolesYProteccionCsrf() throws Exception {
        mvc.perform(get("/cursos"))
                .andExpect(status().isOk());

        mvc.perform(get("/cursos/nuevo"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrlPattern("**/login"));

        mvc.perform(get("/cursos/nuevo").with(user(student).roles("USER")))
                .andExpect(status().isForbidden());

        // Caso W3: POST web sin token CSRF devuelve 403
        mvc.perform(post("/cursos")
                        .with(user(admin).roles("ADMIN"))
                        .param("titulo", "Curso Sin CSRF")
                        .param("horas", "12")
                        .param("categoriaId", "2"))
                .andExpect(status().isForbidden());

        // POST web válido con CSRF
        mvc.perform(post("/cursos")
                        .with(user(admin).roles("ADMIN"))
                        .with(csrf())
                        .param("titulo", "Curso Web Valido " + UUID.randomUUID())
                        .param("horas", "20")
                        .param("categoriaId", "2"))
                .andExpect(status().isFound());
    }

    @Test
    void cambioEnApiSeReflejaEnWebYRespetaRoles() throws Exception {
        String base = "/api/v1/cursos";
        String editor = bearerAdminDesdeHttp();
        String lector = bearer(student);
        String titulo = "TechLab S16 " + UUID.randomUUID();

        mvc.perform(post(base).header("Authorization", lector)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cursoJson(titulo, 24)))
                .andExpect(status().isForbidden());

        MvcResult creado = mvc.perform(post(base).header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cursoJson(titulo, 24)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.categoriaId").value(2))
                .andReturn();

        Number id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        String api = base + "/" + id;
        String web = "/cursos/" + id;

        String location = creado.getResponse().getHeader("Location");
        assertNotNull(location, "Falta Location en la respuesta 201");
        assertTrue(location.endsWith(api), "Location no apunta al curso creado");

        mvc.perform(get(api).header("Authorization", lector))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value(titulo))
                .andExpect(jsonPath("$.categoriaNombre").value("Back-end"));

        mvc.perform(get(web)).andExpect(status().isOk())
                .andExpect(content().string(containsString(titulo)));

        String editado = titulo + " revisado";
        mvc.perform(put(api).header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cursoJson(editado, 32)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value(editado))
                .andExpect(jsonPath("$.horas").value(32));

        mvc.perform(get(web)).andExpect(status().isOk())
                .andExpect(content().string(containsString(editado)));

        mvc.perform(delete(api).header("Authorization", editor))
                .andExpect(status().isNoContent());

        mvc.perform(get(api).header("Authorization", lector))
                .andExpect(status().isNotFound());
    }

    // Reto de consolidación (Guía Paso 10): duplicado por API devuelve 409 y conserva datos originales
    @Test
    void tituloDuplicadoEnApiDevuelve409YConservaOriginal() throws Exception {
        String base = "/api/v1/cursos";
        String editor = bearerAdminDesdeHttp();
        String lector = bearer(student);
        String titulo = "TechLab S16 Unico " + UUID.randomUUID();

        MvcResult creado = mvc.perform(post(base)
                        .header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cursoJson(titulo, 24)))
                .andExpect(status().isCreated())
                .andReturn();

        Number id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");

        // Repite POST con Bearer de ADMIN y el mismo título -> 409 Conflict
        mvc.perform(post(base)
                        .header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cursoJson(titulo, 40)))
                .andExpect(status().isConflict());

        // Verifica que el GET del ID original conserva sus datos (24 horas)
        mvc.perform(get(base + "/" + id)
                        .header("Authorization", lector))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value(titulo))
                .andExpect(jsonPath("$.horas").value(24));
    }
}
