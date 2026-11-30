package com.belmonte.viajes.dto;

import jakarta.validation.constraints.NotNull;

public record AsignarConductorRequest(
        @NotNull(message = "El ID del conductor es obligatorio")
        Long conductorId,
        String nombreConductor,
        String telefonoConductor
) {
}
