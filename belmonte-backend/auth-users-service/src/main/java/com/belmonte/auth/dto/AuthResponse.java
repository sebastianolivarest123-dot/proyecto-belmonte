package com.belmonte.auth.dto;

public record AuthResponse(
        String token,
        String tipo,
        long expiraEnMs,
        UsuarioDto usuario
) {
}
