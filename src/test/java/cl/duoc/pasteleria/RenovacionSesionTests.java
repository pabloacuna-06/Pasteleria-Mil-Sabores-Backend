package cl.duoc.pasteleria;

import cl.duoc.pasteleria.config.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.transaction.Transactional;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RenovacionSesionTests {
    private static final String COOKIE = "pasteleria_renovacion";
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;

    @Test
    void rotaCookieYRevocaRenovacionAlCerrarSesion() throws Exception {
        MockHttpServletResponse alta = api.perform(post("/api/v1/auth/registro").secure(true)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"nombre":"Cliente prueba","email":"nueva-sesion@pasteleria.test","clave":"TemporalA1909"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andReturn().getResponse();
        String cookieAlta = alta.getHeader("Set-Cookie");
        assertNotNull(cookieAlta);
        assertTrue(cookieAlta.contains("HttpOnly"));
        assertTrue(cookieAlta.contains("Secure"));
        assertTrue(cookieAlta.contains("SameSite=Strict"));
        assertTrue(cookieAlta.contains("Path=/api/v1/auth"));
        String primera = valorCookie(alta);
        assertFalse(alta.getContentAsString().contains(primera));

        MockHttpServletResponse renovada = api.perform(post("/api/v1/auth/renovar").cookie(new Cookie(COOKIE, primera)))
                .andExpect(status().isOk()).andReturn().getResponse();
        String segunda = valorCookie(renovada);
        assertNotEquals(primera, segunda);
        String jwt = json.readTree(renovada.getContentAsString()).path("token").asText();
        assertNotEquals(json.readTree(alta.getContentAsString()).path("token").asText(), jwt);

        api.perform(get("/api/v1/usuarios/yo").header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nueva-sesion@pasteleria.test"));
        api.perform(post("/api/v1/auth/renovar").cookie(new Cookie(COOKIE, primera)))
                .andExpect(status().isUnauthorized()).andExpect(header().doesNotExist("Set-Cookie"));
        api.perform(post("/api/v1/auth/logout").cookie(new Cookie(COOKIE, segunda)))
                .andExpect(status().isNoContent()).andExpect(cookie().maxAge(COOKIE, 0));
        api.perform(post("/api/v1/auth/renovar").cookie(new Cookie(COOKIE, segunda)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void permiteCookieDesdeElFrontendLocalYExigeCookieParaRenovar() throws Exception {
        api.perform(options("/api/v1/auth/login").header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "POST").header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
        api.perform(post("/api/v1/auth/renovar")).andExpect(status().isUnauthorized());
    }

    @Test
    void generaClaveLocalDistintaEnCadaArranqueCuandoNoEstaConfigurada() {
        SecurityConfig seguridad = new SecurityConfig(null);
        byte[] primera = seguridad.jwtSigningKey("").getEncoded();
        byte[] segunda = seguridad.jwtSigningKey("").getEncoded();
        assertEquals(32, primera.length);
        assertFalse(Arrays.equals(primera, segunda));
    }

    private String valorCookie(MockHttpServletResponse respuesta) {
        return respuesta.getHeader("Set-Cookie").split(";", 2)[0].substring(COOKIE.length() + 1);
    }
}
