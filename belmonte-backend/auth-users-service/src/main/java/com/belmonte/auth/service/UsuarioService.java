package com.belmonte.auth.service;

import com.belmonte.auth.dto.UsuarioDto;
import com.belmonte.auth.repository.UsuarioRepository;
import com.belmonte.common.exception.ResourceNotFoundException;
import com.belmonte.common.model.RolUsuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listarPorRol(RolUsuario rol) {
        return usuarioRepository.findByRolAndActivoTrueOrderByNombreAsc(rol)
                .stream()
                .map(UsuarioDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDto obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .map(UsuarioDto::from)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
    }
}
