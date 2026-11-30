package cl.duoc.pasteleria.controller;

import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/yo")
    public Usuario perfil(Authentication authentication) {
        return usuarioService.buscarPorEmail(authentication.getName());
    }
}
