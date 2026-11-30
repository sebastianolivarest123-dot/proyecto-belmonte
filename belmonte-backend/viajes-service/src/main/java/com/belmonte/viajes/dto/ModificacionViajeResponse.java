package com.belmonte.viajes.dto;

import com.belmonte.viajes.model.EstadoModificacion;
import com.belmonte.viajes.model.ModificacionViaje;
import com.belmonte.viajes.model.Viaje;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record ModificacionViajeResponse(
        Long id,
        Long viajeId,
        String codigoViaje,
        String nombrePasajero,
        String destinoActual,
        LocalDate fechaActual,
        LocalTime horaActual,
        String numeroVueloActual,
        String nuevoDestinoDireccion,
        BigDecimal nuevoDestinoLat,
        BigDecimal nuevoDestinoLng,
        LocalDate nuevaFechaViaje,
        LocalTime nuevaHoraPartida,
        String nuevoNumeroVuelo,
        String motivo,
        EstadoModificacion estado,
        Instant creadaEn
) {
    public static ModificacionViajeResponse from(ModificacionViaje m) {
        Viaje v = m.getViaje();
        return new ModificacionViajeResponse(
                m.getId(),
                v.getId(),
                v.getCodigo(),
                v.getNombrePasajero(),
                v.getDestinoDireccion(),
                v.getFechaViaje(),
                v.getHoraPartida(),
                v.getNumeroVuelo(),
                m.getNuevoDestinoDireccion(),
                m.getNuevoDestinoLat(),
                m.getNuevoDestinoLng(),
                m.getNuevaFechaViaje(),
                m.getNuevaHoraPartida(),
                m.getNuevoNumeroVuelo(),
                m.getMotivo(),
                m.getEstado(),
                m.getCreadaEn()
        );
    }
}
