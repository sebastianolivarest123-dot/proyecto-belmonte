package com.belmonte.notificaciones.repository;

import com.belmonte.notificaciones.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByUsuarioDestinoIdOrderByCreadaEnDescIdDesc(Long usuarioDestinoId);

    long countByUsuarioDestinoIdAndLeidaFalse(Long usuarioDestinoId);

    @Modifying
    @Query("UPDATE Notificacion n SET n.leida = true WHERE n.usuarioDestinoId = :usuarioId AND n.leida = false")
    int marcarTodasComoLeidas(@Param("usuarioId") Long usuarioId);
}
