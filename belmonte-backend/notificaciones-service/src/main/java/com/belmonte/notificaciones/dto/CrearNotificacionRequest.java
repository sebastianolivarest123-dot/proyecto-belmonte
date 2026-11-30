package com.belmonte.notificaciones.dto;

import com.belmonte.notificaciones.model.TipoNotificacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearNotificacionRequest(
        @NotNull(message = "El usuario destino es obligatorio")
        Long usuarioDestinoId,

        Long viajeId,

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 120)
        String titulo,

        @NotBlank(message = "El mensaje es obligatorio")
        @Size(max = 500)
        String mensaje,

        @NotNull(message = "El tipo de notificación es obligatorio")
        TipoNotificacion tipo
) {
}
