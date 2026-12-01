package pe.edu.utp.techlabweb.security;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlabweb.security.model.UserAccount;
import pe.edu.utp.techlabweb.security.repository.UserAccountRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class JwtSecurityIntegrationTests {

    private static final String PASSWORD = "Prueba-local-16!";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserAccountRepository users;

    @Autowired
    private PasswordEncoder encoder;

    private String admin;
    private String student;

    @BeforeEach
    void prepare() {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        admin = "admin_" + suffix;
        student = "student_" + suffix;
        users.save(new UserAccount(admin, encoder.encode(PASSWORD), true,
                Set.of("ROLE_USER", "ROLE_ADMIN")));
        users.save(new UserAccount(student, encoder.encode(PASSWORD), true,
                Set.of("ROLE_USER")));
        users.flush();
    }

    private String bearerDesdeHttp(String username) throws Exception {
        String body = """
                {"username":"%s","password":"%s"}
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

    private String cafeJson(String nombre, String descripcion, double precio, long categoriaId) {
        return """
                {"nombre":"%s","descripcion":"%s","imagen":"/imagenes/cafee.jpg","categoriaId":%d,"precioDesde":%.2f,"precioPeque":"-","precioMediano":"S/ %.2f","precioGrande":"-"}
                """.formatted(nombre, descripcion, categoriaId, precio, precio);
    }

    @Test
    void apiRequiereTokenYValidaPayload() throws Exception {
        mvc.perform(get("/api/v1/cafes"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/v1/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"clave-incorrecta"}
                                """.formatted(admin)))
                .andExpect(status().isUnauthorized());

        String editor = bearerDesdeHttp(admin);
        mvc.perform(post("/api/v1/cafes")
                        .header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cambioEnApiSeReflejaEnWebYRespetaRoles() throws Exception {
        String base = "/api/v1/cafes";
        String editor = bearerDesdeHttp(admin);
        String lector = bearerDesdeHttp(student);
        String nombre = "Cold Brew S16 " + UUID.randomUUID().toString().substring(0, 8);

        mvc.perform(post(base).header("Authorization", lector)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cafeJson(nombre, "Infusionado en frio", 14.00, 2)))
                .andExpect(status().isForbidden());

        MvcResult creado = mvc.perform(post(base).header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cafeJson(nombre, "Infusionado en frio", 14.00, 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.categoriaId").value(2))
                .andReturn();

        Number id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        String api = base + "/" + id;
        String web = "/coffe/" + id;
        String location = creado.getResponse().getHeader("Location");
        assertNotNull(location, "Falta Location en la respuesta 201");
        assertTrue(location.endsWith(api), "Location no apunta al recurso creado");

        mvc.perform(get(api).header("Authorization", lector))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value(nombre))
                .andExpect(jsonPath("$.categoriaNombre").value("Frio"));

        mvc.perform(get(web))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(nombre)));

        String editado = nombre + " revisado";
        mvc.perform(put(api).header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cafeJson(editado, "Receta ajustada", 16.00, 2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value(editado))
                .andExpect(jsonPath("$.precioDesde").value(16.0));

        mvc.perform(get(web))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(editado)));

        mvc.perform(delete(api).header("Authorization", editor))
                .andExpect(status().isNoContent());

        mvc.perform(get(api).header("Authorization", lector))
                .andExpect(status().isNotFound());
    }

    @Test
    void nombreDuplicadoDevuelve409YConservaDatosOriginales() throws Exception {
        String base = "/api/v1/cafes";
        String editor = bearerDesdeHttp(admin);
        String lector = bearerDesdeHttp(student);
        String nombre = "Latte Unico " + UUID.randomUUID().toString().substring(0, 8);

        MvcResult creado = mvc.perform(post(base).header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cafeJson(nombre, "Descripcion original", 11.50, 1)))
                .andExpect(status().isCreated())
                .andReturn();

        Number id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");

        mvc.perform(post(base).header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cafeJson(nombre, "Intento duplicado", 19.00, 2)))
                .andExpect(status().isConflict());

        mvc.perform(get(base + "/" + id).header("Authorization", lector))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value(nombre))
                .andExpect(jsonPath("$.descripcion").value("Descripcion original"))
                .andExpect(jsonPath("$.precioDesde").value(11.5));
    }

    @Test
    void apiPostresComparteServicioYRespetaRoles() throws Exception {
        String lector = bearerDesdeHttp(student);
        String editor = bearerDesdeHttp(admin);

        mvc.perform(get("/api/v1/postres").header("Authorization", lector))
                .andExpect(status().isOk());

        String payload = """
                {"nombre":"Brownie S16 %s","descripcion":"Cacao intenso","precio":9.50,"imagen":"cheesecake.jpg","calorias":310,"tamano":"150g","disponibilidad":"Disponible"}
                """.formatted(UUID.randomUUID().toString().substring(0, 8));

        mvc.perform(post("/api/v1/postres").header("Authorization", lector)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());

        MvcResult creado = mvc.perform(post("/api/v1/postres").header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        Number id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        mvc.perform(delete("/api/v1/postres/" + id).header("Authorization", editor))
                .andExpect(status().isNoContent());
    }
}
