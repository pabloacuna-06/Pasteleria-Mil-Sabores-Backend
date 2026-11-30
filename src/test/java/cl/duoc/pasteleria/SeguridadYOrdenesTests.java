package cl.duoc.pasteleria;

import cl.duoc.pasteleria.model.Categoria;
import cl.duoc.pasteleria.model.Producto;
import cl.duoc.pasteleria.model.Rol;
import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.repository.CategoriaRepository;
import cl.duoc.pasteleria.repository.ProductoRepository;
import cl.duoc.pasteleria.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SeguridadYOrdenesTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registraClienteProtegeEndpointsYCalculaElTotalEnElServidor() throws Exception {
        Categoria categoria = categoriaRepository.save(new Categoria("Prueba"));
        Producto producto = new Producto();
        producto.setCodigo("PR001");
        producto.setNombre("Producto de prueba");
        producto.setPrecio(2500);
        producto.setDescripcion("Producto usado en la prueba");
        producto.setOferta(false);
        producto.setCategoria(categoria);
        producto = productoRepository.save(producto);

        MvcResult registro = mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Cliente Prueba",
                                  "email": "cliente@prueba.cl",
                                  "clave": "secreto123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andReturn();

        var usuario = usuarioRepository.findByEmail("cliente@prueba.cl").orElseThrow();
        assertEquals(Rol.CLIENTE, usuario.getRol());
        assertNotEquals("secreto123", usuario.getClave());

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        JsonNode respuestaRegistro = objectMapper.readTree(registro.getResponse().getContentAsString());
        String token = respuestaRegistro.get("token").asText();

        MvcResult ordenCreada = mockMvc.perform(post("/api/v1/ordenes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "direccion": "Calle de prueba 123",
                                  "formaEntrega": "Despacho a domicilio",
                                  "items": [
                                    { "productoId": %d, "cantidad": 3 }
                                  ]
                                }
                                """.formatted(producto.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(7500))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.detalles[0].precioUnitario").value(2500))
                .andExpect(jsonPath("$.detalles[0].subtotal").value(7500))
                .andReturn();

        mockMvc.perform(get("/api/v1/ordenes")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        Usuario vendedor = new Usuario();
        vendedor.setNombre("Vendedor Prueba");
        vendedor.setEmail("vendedor@prueba.cl");
        vendedor.setClave(passwordEncoder.encode("vendedor123"));
        vendedor.setRol(Rol.VENDEDOR);
        usuarioRepository.save(vendedor);

        MvcResult loginVendedor = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "vendedor@prueba.cl",
                                  "clave": "vendedor123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("VENDEDOR"))
                .andReturn();

        String tokenVendedor = objectMapper.readTree(loginVendedor.getResponse().getContentAsString())
                .get("token").asText();
        Long ordenId = objectMapper.readTree(ordenCreada.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(get("/api/v1/ordenes")
                        .header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ordenId))
                .andExpect(jsonPath("$[0].detalles[0].precioUnitario").value(2500));

        mockMvc.perform(get("/api/v1/productos").header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/productos/{id}", producto.getId())
                        .header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/productos").header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/productos/{id}", producto.getId())
                        .header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/productos/{id}", producto.getId())
                        .header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/v1/ordenes/{id}/estado", ordenId)
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"EN_PREPARACION\"}"))
                .andExpect(status().isForbidden());

        Usuario administrador = new Usuario();
        administrador.setNombre("Administrador Prueba");
        administrador.setEmail("admin-roles@pasteleria.test");
        administrador.setClave(passwordEncoder.encode("ClaveRolesPrueba1"));
        administrador.setRol(Rol.ADMINISTRADOR);
        usuarioRepository.save(administrador);

        MvcResult loginAdministrador = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin-roles@pasteleria.test\",\"clave\":\"ClaveRolesPrueba1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("ADMINISTRADOR"))
                .andReturn();
        String tokenAdministrador = objectMapper.readTree(loginAdministrador.getResponse().getContentAsString())
                .get("token").asText();

        mockMvc.perform(patch("/api/v1/ordenes/{id}/estado", ordenId)
                        .header("Authorization", "Bearer " + tokenAdministrador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"EN_PREPARACION\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_PREPARACION"));

        mockMvc.perform(get("/api/v1/ordenes/mias")
                        .header("Authorization", "Bearer " + tokenAdministrador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
