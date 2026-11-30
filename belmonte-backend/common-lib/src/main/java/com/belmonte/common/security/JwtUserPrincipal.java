package com.belmonte.common.security;

import com.belmonte.common.model.RolUsuario;

public record JwtUserPrincipal(
        Long id,
        String correo,
        String nombreCompleto,
        RolUsuario rol
) {
}
