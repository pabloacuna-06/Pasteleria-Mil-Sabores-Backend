package cl.duoc.pasteleria.repository;

import cl.duoc.pasteleria.model.Orden;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdenRepository extends JpaRepository<Orden, Long> {
    List<Orden> findByUsuarioEmailOrderByFechaDesc(String email);
    List<Orden> findAllByOrderByFechaDesc();
}
