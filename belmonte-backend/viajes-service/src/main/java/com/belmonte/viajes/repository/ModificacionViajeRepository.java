package com.belmonte.viajes.repository;

import com.belmonte.viajes.model.EstadoModificacion;
import com.belmonte.viajes.model.ModificacionViaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ModificacionViajeRepository extends JpaRepository<ModificacionViaje, Long> {

    @Query("SELECT m FROM ModificacionViaje m JOIN FETCH m.viaje WHERE m.estado = :estado ORDER BY m.creadaEn DESC")
    List<ModificacionViaje> findByEstadoWithViaje(@Param("estado") EstadoModificacion estado);

    boolean existsByViajeIdAndEstado(Long viajeId, EstadoModificacion estado);
}
