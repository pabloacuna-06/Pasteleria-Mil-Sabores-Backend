package cl.duoc.pasteleria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "sesiones_renovacion")
public class SesionRenovacion {

    @Id
    @Column(length = 64)
    private String huella;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private Instant venceEn;

    protected SesionRenovacion() {
    }

    public SesionRenovacion(String huella, Usuario usuario, Instant venceEn) {
        this.huella = huella;
        this.usuario = usuario;
        this.venceEn = venceEn;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Instant getVenceEn() {
        return venceEn;
    }
}
