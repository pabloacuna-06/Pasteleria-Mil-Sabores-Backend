package cl.duoc.pasteleria.repository;

import cl.duoc.pasteleria.model.SesionRenovacion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface SesionRenovacionRepository extends JpaRepository<SesionRenovacion, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SesionRenovacion s where s.huella = :huella")
    Optional<SesionRenovacion> buscarParaActualizar(@Param("huella") String huella);

    void deleteByVenceEnBefore(Instant instante);
}
