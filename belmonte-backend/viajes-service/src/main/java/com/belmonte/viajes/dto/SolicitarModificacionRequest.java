package com.belmonte.viajes.dto;

import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record SolicitarModificacionRequest(
        @Size(max = 255)
        String nuevoDestinoDireccion,
        BigDecimal nuevoDestinoLat,
        BigDecimal nuevoDestinoLng,
        LocalDate nuevaFechaViaje,
        LocalTime nuevaHoraPartida,
        @Size(max = 30)
        String nuevoNumeroVuelo,
        @Size(max = 255)
        String motivo
) {
}
