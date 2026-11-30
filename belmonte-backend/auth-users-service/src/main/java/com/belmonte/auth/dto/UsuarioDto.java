package com.belmonte.auth.dto;

import com.belmonte.auth.model.Usuario;
import com.belmonte.common.model.RolUsuario;

import java.time.LocalDate;

public record UsuarioDto(
        Long id,
        String nombre,
        String apellido,
        String nombreCompleto,
        String correo,
        String telefono,
        LocalDate fechaNacimiento,
        RolUsuario rol,
        boolean activo
) {
    public static UsuarioDto from(Usuario u) {
        return new UsuarioDto(
                u.getId(),
                u.getNombre(),
                u.getApellido(),
                u.getNombreCompleto(),
                u.getCorreo(),
                u.getTelefono(),
                u.getFechaNacimiento(),
                u.getRol(),
                u.isActivo()
        );
    }
}
