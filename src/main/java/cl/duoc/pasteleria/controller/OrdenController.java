package cl.duoc.pasteleria.controller;

import cl.duoc.pasteleria.dto.ActualizarEstadoRequest;
import cl.duoc.pasteleria.dto.CrearOrdenRequest;
import cl.duoc.pasteleria.model.Orden;
import cl.duoc.pasteleria.service.OrdenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ordenes")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @PostMapping
    public ResponseEntity<Orden> crear(@Valid @RequestBody CrearOrdenRequest datos,
                                       Authentication authentication) {
        Orden orden = ordenService.crear(authentication.getName(), datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(orden);
    }

    @GetMapping("/mias")
    public List<Orden> listarMias(Authentication authentication) {
        return ordenService.listarDelCliente(authentication.getName());
    }

    @GetMapping
    public List<Orden> listarTodas() {
        return ordenService.listarTodas();
    }

    @PatchMapping("/{id}/estado")
    public Orden cambiarEstado(@PathVariable Long id,
                               @Valid @RequestBody ActualizarEstadoRequest datos) {
        return ordenService.cambiarEstado(id, datos.getEstado());
    }
}
