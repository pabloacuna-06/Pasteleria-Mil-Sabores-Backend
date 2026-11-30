package cl.duoc.pasteleria.dto;

import cl.duoc.pasteleria.model.Usuario;

public class AuthResponse {

    private final String token;
    private final String tipo = "Bearer";
    private final Long id;
    private final String nombre;
    private final String email;
    private final String rol;

    public AuthResponse(String token, Usuario usuario) {
        this.token = token;
        this.id = usuario.getId();
        this.nombre = usuario.getNombre();
        this.email = usuario.getEmail();
        this.rol = usuario.getRol().name();
    }

    public String getToken() {
        return token;
    }

    public String getTipo() {
        return tipo;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getRol() {
        return rol;
    }
}
