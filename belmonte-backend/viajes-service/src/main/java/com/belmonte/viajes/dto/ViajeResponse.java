package com.belmonte.viajes.dto;

import com.belmonte.viajes.model.EstadoViaje;
import com.belmonte.viajes.model.Viaje;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record ViajeResponse(
        Long id,
        String codigo,
        Long solicitanteId,
        String nombrePasajero,
        String telefonoPasajero,
        ConductorResumenDto conductor,
        LocalDate fechaViaje,
        LocalTime horaPartida,
        CoordenadaDto origen,
        CoordenadaDto destino,
        String numeroVuelo,
        int cantidadPasajeros,
        String observaciones,
        EstadoViaje estado,
        String qrToken,
        boolean tieneModificacionPendiente,
        Instant iniciadoEn,
        Instant finalizadoEn
) {
    public static ViajeResponse from(Viaje v, boolean tieneModificacionPendiente) {
        ConductorResumenDto conductorDto = v.getConductorId() != null
                ? new ConductorResumenDto(v.getConductorId(), v.getNombreConductor(), v.getTelefonoConductor())
                : null;
        return new ViajeResponse(
                v.getId(),
                v.getCodigo(),
                v.getSolicitanteId(),
                v.getNombrePasajero(),
                v.getTelefonoPasajero(),
                conductorDto,
                v.getFechaViaje(),
                v.getHoraPartida(),
                new CoordenadaDto(v.getOrigenDireccion(), v.getOrigenLat(), v.getOrigenLng()),
                new CoordenadaDto(v.getDestinoDireccion(), v.getDestinoLat(), v.getDestinoLng()),
                v.getNumeroVuelo(),
                v.getCantidadPasajeros(),
                v.getObservaciones(),
                v.getEstado(),
                v.getQrToken(),
                tieneModificacionPendiente,
                v.getIniciadoEn(),
                v.getFinalizadoEn()
        );
    }
}
