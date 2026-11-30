package com.belmonte.auth.controller;

import com.belmonte.auth.dto.UsuarioDto;
import com.belmonte.auth.service.UsuarioService;
import com.belmonte.common.model.RolUsuario;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("service", "auth-users-service", "status", "UP"));
    }

    @GetMapping("/usuarios/conductores")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'INTERNAL')")
    public ResponseEntity<List<UsuarioDto>> listarConductores() {
        return ResponseEntity.ok(usuarioService.listarPorRol(RolUsuario.CONDUCTOR));
    }

    @GetMapping("/usuarios/por-rol/{rol}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'INTERNAL')")
    public ResponseEntity<List<UsuarioDto>> listarPorRol(@PathVariable RolUsuario rol) {
        return ResponseEntity.ok(usuarioService.listarPorRol(rol));
    }

    @GetMapping("/usuarios/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UsuarioDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }
}
