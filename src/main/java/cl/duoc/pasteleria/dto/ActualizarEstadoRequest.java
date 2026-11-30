package cl.duoc.pasteleria.dto;

import cl.duoc.pasteleria.model.EstadoOrden;
import jakarta.validation.constraints.NotNull;

public class ActualizarEstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoOrden estado;

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        this.estado = estado;
    }
}
