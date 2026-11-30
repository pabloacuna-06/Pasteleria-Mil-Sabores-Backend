package cl.duoc.pasteleria.controller;

import cl.duoc.pasteleria.dto.AuthResponse;
import cl.duoc.pasteleria.dto.LoginRequest;
import cl.duoc.pasteleria.dto.RegistroRequest;
import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.service.SesionService;
import cl.duoc.pasteleria.service.SesionService.SesionEmitida;
import cl.duoc.pasteleria.service.UsuarioService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final String COOKIE = "pasteleria_renovacion";
    private static final String RUTA_COOKIE = "/api/v1/auth";

    private final UsuarioService usuarioService;
    private final SesionService sesionService;
    private final AuthenticationManager authenticationManager;

    public AuthController(UsuarioService usuarioService,
                          SesionService sesionService,
                          AuthenticationManager authenticationManager) {
        this.usuarioService = usuarioService;
        this.sesionService = sesionService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest datos,
            @Parameter(hidden = true) @CookieValue(name = COOKIE, required = false) String renovacion,
            HttpServletRequest request) {
        Usuario usuario = usuarioService.registrarCliente(datos);
        return responder(sesionService.iniciar(usuario, renovacion), HttpStatus.CREATED, request.isSecure());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest datos,
            @Parameter(hidden = true) @CookieValue(name = COOKIE, required = false) String renovacion,
            HttpServletRequest request) {
        String email = datos.getEmail().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, datos.getClave()));

        Usuario usuario = usuarioService.buscarPorEmail(email);
        return responder(sesionService.iniciar(usuario, renovacion), HttpStatus.OK, request.isSecure());
    }

    @PostMapping("/renovar")
    public ResponseEntity<AuthResponse> renovar(
            @Parameter(hidden = true) @CookieValue(name = COOKIE, required = false) String renovacion,
            HttpServletRequest request) {
        return sesionService.renovar(renovacion)
                .map(sesion -> responder(sesion, HttpStatus.OK, request.isSecure()))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .cacheControl(CacheControl.noStore()).build());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Parameter(hidden = true) @CookieValue(name = COOKIE, required = false) String renovacion,
            HttpServletRequest request) {
        sesionService.cerrar(renovacion);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO, request.isSecure()).toString())
                .build();
    }

    private ResponseEntity<AuthResponse> responder(SesionEmitida sesion, HttpStatus estado, boolean segura) {
        Duration duracion = Duration.between(Instant.now(), sesion.venceEn());
        return ResponseEntity.status(estado)
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, cookie(sesion.renovacion(), duracion, segura).toString())
                .body(sesion.respuesta());
    }

    private ResponseCookie cookie(String valor, Duration duracion, boolean segura) {
        return ResponseCookie.from(COOKIE, valor)
                .httpOnly(true)
                .secure(segura)
                .sameSite("Strict")
                .path(RUTA_COOKIE)
                .maxAge(duracion.isNegative() ? Duration.ZERO : duracion)
                .build();
    }
}
