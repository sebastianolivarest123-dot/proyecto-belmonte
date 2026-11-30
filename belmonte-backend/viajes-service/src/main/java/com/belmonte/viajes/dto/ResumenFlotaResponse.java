package com.belmonte.viajes.dto;

public record ResumenFlotaResponse(
        long total,
        long pendientes,
        long asignados,
        long enCurso,
        long finalizados,
        long rechazados
) {
}
