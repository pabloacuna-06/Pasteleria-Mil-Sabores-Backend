package cl.duoc.pasteleria.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

public class CrearOrdenRequest {

    @Valid
    @NotEmpty(message = "La orden debe tener al menos un producto")
    private List<ItemOrdenRequest> items = new ArrayList<>();

    @NotBlank(message = "La direccion es obligatoria")
    private String direccion;

    @NotBlank(message = "La forma de entrega es obligatoria")
    private String formaEntrega;

    public List<ItemOrdenRequest> getItems() {
        return items;
    }

    public void setItems(List<ItemOrdenRequest> items) {
        this.items = items;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getFormaEntrega() {
        return formaEntrega;
    }

    public void setFormaEntrega(String formaEntrega) {
        this.formaEntrega = formaEntrega;
    }
}
