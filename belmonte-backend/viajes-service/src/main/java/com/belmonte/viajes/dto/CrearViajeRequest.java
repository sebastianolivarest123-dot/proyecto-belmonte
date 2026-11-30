package com.belmonte.viajes.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record CrearViajeRequest(
        @Size(max = 150)
        String nombrePasajero,

        @Size(max = 30)
        String telefonoPasajero,

        @NotNull(message = "La fecha del viaje es obligatoria")
        LocalDate fechaViaje,

        @NotNull(message = "La hora de partida es obligatoria")
        LocalTime horaPartida,

        @NotBlank(message = "La dirección de origen es obligatoria")
        @Size(max = 255)
        String origenDireccion,

        @NotNull(message = "La latitud de origen es obligatoria")
        @DecimalMin(value = "-90.0", message = "Latitud de origen fuera de rango")
        @DecimalMax(value = "90.0", message = "Latitud de origen fuera de rango")
        BigDecimal origenLat,

        @NotNull(message = "La longitud de origen es obligatoria")
        @DecimalMin(value = "-180.0", message = "Longitud de origen fuera de rango")
        @DecimalMax(value = "180.0", message = "Longitud de origen fuera de rango")
        BigDecimal origenLng,

        @NotBlank(message = "La dirección de destino es obligatoria")
        @Size(max = 255)
        String destinoDireccion,

        @NotNull(message = "La latitud de destino es obligatoria")
        @DecimalMin(value = "-90.0", message = "Latitud de destino fuera de rango")
        @DecimalMax(value = "90.0", message = "Latitud de destino fuera de rango")
        BigDecimal destinoLat,

        @NotNull(message = "La longitud de destino es obligatoria")
        @DecimalMin(value = "-180.0", message = "Longitud de destino fuera de rango")
        @DecimalMax(value = "180.0", message = "Longitud de destino fuera de rango")
        BigDecimal destinoLng,

        @Size(max = 30, message = "El número de vuelo no puede superar los 30 caracteres")
        String numeroVuelo,

        @Min(value = 1, message = "Debe haber al menos 1 pasajero")
        @Max(value = 20, message = "Máximo 20 pasajeros por traslado")
        int cantidadPasajeros,

        @Size(max = 1000)
        String observaciones
) {
}
