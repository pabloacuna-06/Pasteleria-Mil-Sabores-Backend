package cl.duoc.pasteleria.config;

import cl.duoc.pasteleria.model.Rol;
import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UsuariosIniciales implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.usuarios.admin.email:}")
    private String adminEmail;

    @Value("${app.usuarios.admin.clave:}")
    private String adminClave;

    @Value("${app.usuarios.vendedor.email:}")
    private String vendedorEmail;

    @Value("${app.usuarios.vendedor.clave:}")
    private String vendedorClave;

    public UsuariosIniciales(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        crearSiSeConfiguro("Administrador", adminEmail, adminClave, Rol.ADMINISTRADOR);
        crearSiSeConfiguro("Vendedor", vendedorEmail, vendedorClave, Rol.VENDEDOR);
    }

    private void crearSiSeConfiguro(String nombre, String email, String clave, Rol rol) {
        if (email == null || email.isBlank() || clave == null || clave.isBlank()) {
            return;
        }

        String emailLimpio = email.trim().toLowerCase();
        if (usuarioRepository.existsByEmail(emailLimpio)) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(emailLimpio);
        usuario.setClave(passwordEncoder.encode(clave));
        usuario.setRol(rol);
        usuarioRepository.save(usuario);
    }
}
