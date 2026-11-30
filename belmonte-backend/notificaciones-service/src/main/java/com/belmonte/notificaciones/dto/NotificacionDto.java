package com.belmonte.notificaciones.dto;

import com.belmonte.notificaciones.model.Notificacion;
import com.belmonte.notificaciones.model.TipoNotificacion;

import java.time.Instant;

public record NotificacionDto(
        Long id,
        Long usuarioDestinoId,
        Long viajeId,
        String titulo,
        String mensaje,
        TipoNotificacion tipo,
        boolean leida,
        Instant creadaEn
) {
    public static NotificacionDto from(Notificacion n) {
        return new NotificacionDto(
                n.getId(),
                n.getUsuarioDestinoId(),
                n.getViajeId(),
                n.getTitulo(),
                n.getMensaje(),
                n.getTipo(),
                n.isLeida(),
                n.getCreadaEn()
        );
    }
}
