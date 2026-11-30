package com.belmonte.viajes.dto;

import com.belmonte.common.model.RolUsuario;

public record UsuarioRemotoDto(
        Long id,
        String nombre,
        String apellido,
        String nombreCompleto,
        String correo,
        String telefono,
        RolUsuario rol,
        boolean activo
) {
}
