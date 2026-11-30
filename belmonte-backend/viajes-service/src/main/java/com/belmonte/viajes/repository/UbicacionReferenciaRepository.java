package com.belmonte.viajes.repository;

import com.belmonte.viajes.model.UbicacionReferencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UbicacionReferenciaRepository extends JpaRepository<UbicacionReferencia, Long> {
    List<UbicacionReferencia> findAllByOrderByCategoriaAscNombreAsc();
    boolean existsByNombreIgnoreCase(String nombre);
}
