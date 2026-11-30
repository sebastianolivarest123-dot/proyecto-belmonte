package com.belmonte.viajes.dto;

import jakarta.validation.constraints.NotBlank;

public record IniciarQrRequest(
        @NotBlank(message = "El código QR es obligatorio")
        String qrToken
) {
}
