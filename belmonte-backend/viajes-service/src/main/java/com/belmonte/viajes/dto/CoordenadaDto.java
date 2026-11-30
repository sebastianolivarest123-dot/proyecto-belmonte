package com.belmonte.viajes.dto;

import java.math.BigDecimal;

public record CoordenadaDto(
        String direccion,
        BigDecimal lat,
        BigDecimal lng
) {
}
