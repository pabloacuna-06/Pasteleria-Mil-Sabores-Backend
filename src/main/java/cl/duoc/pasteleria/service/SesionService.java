package cl.duoc.pasteleria.service;

import cl.duoc.pasteleria.dto.AuthResponse;
import cl.duoc.pasteleria.model.SesionRenovacion;
import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.repository.SesionRenovacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class SesionService {

    private static final Duration DURACION = Duration.ofDays(7);

    private final SesionRenovacionRepository sesiones;
    private final JwtService jwtService;
    private final SecureRandom aleatorio = new SecureRandom();

    public SesionService(SesionRenovacionRepository sesiones, JwtService jwtService) {
        this.sesiones = sesiones;
        this.jwtService = jwtService;
    }

    @Transactional
    public SesionEmitida iniciar(Usuario usuario, String tokenAnterior) {
        Instant ahora = Instant.now();
        invalidar(tokenAnterior);
        sesiones.deleteByVenceEnBefore(ahora);
        return emitir(usuario, ahora.plus(DURACION));
    }

    @Transactional
    public Optional<SesionEmitida> renovar(String token) {
        Optional<SesionRenovacion> encontrada = buscarParaActualizar(token);
        if (encontrada.isEmpty()) {
            return Optional.empty();
        }

        SesionRenovacion anterior = encontrada.get();
        sesiones.delete(anterior);
        if (!Instant.now().isBefore(anterior.getVenceEn())) {
            return Optional.empty();
        }

        return Optional.of(emitir(anterior.getUsuario(), anterior.getVenceEn()));
    }

    @Transactional
    public void cerrar(String token) {
        invalidar(token);
    }

    private void invalidar(String token) {
        buscarParaActualizar(token).ifPresent(sesiones::delete);
    }

    private Optional<SesionRenovacion> buscarParaActualizar(String token) {
        if (token == null || token.length() != 43) {
            return Optional.empty();
        }
        return sesiones.buscarParaActualizar(huella(token));
    }

    private SesionEmitida emitir(Usuario usuario, Instant venceEn) {
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        sesiones.save(new SesionRenovacion(huella(token), usuario, venceEn));
        AuthResponse respuesta = new AuthResponse(jwtService.crearToken(usuario), usuario);
        return new SesionEmitida(respuesta, token, venceEn);
    }

    private String huella(String token) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no está disponible", ex);
        }
    }

    public record SesionEmitida(AuthResponse respuesta, String renovacion, Instant venceEn) {
    }
}
