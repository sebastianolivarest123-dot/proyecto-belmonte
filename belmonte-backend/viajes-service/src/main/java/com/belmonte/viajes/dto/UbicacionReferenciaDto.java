package com.belmonte.viajes.dto;

import com.belmonte.viajes.model.UbicacionReferencia;

import java.math.BigDecimal;

public record UbicacionReferenciaDto(
        Long id,
        String nombre,
        String direccion,
        BigDecimal latitud,
        BigDecimal longitud,
        String categoria
) {
    public static UbicacionReferenciaDto from(UbicacionReferencia u) {
        return new UbicacionReferenciaDto(u.getId(), u.getNombre(), u.getDireccion(), u.getLatitud(), u.getLongitud(), u.getCategoria());
    }
}
