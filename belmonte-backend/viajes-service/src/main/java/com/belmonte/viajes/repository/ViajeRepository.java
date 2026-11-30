package com.belmonte.viajes.repository;

import com.belmonte.viajes.model.EstadoViaje;
import com.belmonte.viajes.model.Viaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ViajeRepository extends JpaRepository<Viaje, Long> {

    List<Viaje> findBySolicitanteIdOrderByFechaViajeDescHoraPartidaDescIdDesc(Long solicitanteId);

    List<Viaje> findBySolicitanteIdAndEstadoOrderByFechaViajeDescHoraPartidaDescIdDesc(Long solicitanteId, EstadoViaje estado);

    List<Viaje> findByConductorIdOrderByFechaViajeAscHoraPartidaAsc(Long conductorId);

    List<Viaje> findByConductorIdAndFechaViajeOrderByHoraPartidaAsc(Long conductorId, LocalDate fechaViaje);

    List<Viaje> findByConductorIdAndEstadoOrderByFechaViajeAscHoraPartidaAsc(Long conductorId, EstadoViaje estado);

    List<Viaje> findByConductorIdAndFechaViajeAndEstadoOrderByHoraPartidaAsc(Long conductorId, LocalDate fechaViaje, EstadoViaje estado);

    Optional<Viaje> findByQrToken(String qrToken);

    @Query("""
            SELECT v FROM Viaje v
            WHERE (:estado IS NULL OR v.estado = :estado)
              AND (:fecha IS NULL OR v.fechaViaje = :fecha)
              AND (:conductorId IS NULL OR v.conductorId = :conductorId)
            ORDER BY v.fechaViaje DESC, v.horaPartida DESC, v.id DESC
            """)
    List<Viaje> buscarConFiltros(
            @Param("estado") EstadoViaje estado,
            @Param("fecha") LocalDate fecha,
            @Param("conductorId") Long conductorId
    );

    @Query("""
            SELECT DISTINCT v.conductorId FROM Viaje v
            WHERE v.conductorId IS NOT NULL
              AND v.estado IN (com.belmonte.viajes.model.EstadoViaje.ASIGNADO, com.belmonte.viajes.model.EstadoViaje.EN_CURSO)
              AND v.fechaViaje = :fecha
              AND v.horaPartida = :hora
              AND (:excluirViajeId IS NULL OR v.id <> :excluirViajeId)
            """)
    List<Long> findConductoresOcupados(
            @Param("fecha") LocalDate fecha,
            @Param("hora") LocalTime hora,
            @Param("excluirViajeId") Long excluirViajeId
    );

    @Query("""
            SELECT COUNT(v) > 0 FROM Viaje v
            WHERE v.conductorId = :conductorId
              AND v.estado IN (com.belmonte.viajes.model.EstadoViaje.ASIGNADO, com.belmonte.viajes.model.EstadoViaje.EN_CURSO)
              AND v.fechaViaje = :fecha
              AND v.horaPartida = :hora
              AND v.id <> :excluirViajeId
            """)
    boolean existeConflictoHorarioConductor(
            @Param("conductorId") Long conductorId,
            @Param("fecha") LocalDate fecha,
            @Param("hora") LocalTime hora,
            @Param("excluirViajeId") Long excluirViajeId
    );
}
