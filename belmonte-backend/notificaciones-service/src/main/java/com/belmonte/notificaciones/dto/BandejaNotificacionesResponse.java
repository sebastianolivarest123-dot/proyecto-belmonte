package com.belmonte.notificaciones.dto;

import java.util.List;

public record BandejaNotificacionesResponse(
        long noLeidas,
        List<NotificacionDto> notificaciones
) {
}
