package com.belmonte.auth.repository;

import com.belmonte.auth.model.Usuario;
import com.belmonte.common.model.RolUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
    List<Usuario> findByRolAndActivoTrueOrderByNombreAsc(RolUsuario rol);
}
