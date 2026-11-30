package com.belmonte.notificaciones.controller;

import com.belmonte.common.security.JwtUserPrincipal;
import com.belmonte.notificaciones.dto.BandejaNotificacionesResponse;
import com.belmonte.notificaciones.dto.CrearNotificacionRequest;
import com.belmonte.notificaciones.dto.NotificacionDto;
import com.belmonte.notificaciones.service.NotificacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("service", "notificaciones-service", "status", "UP"));
    }

    @PostMapping("/notificaciones")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'INTERNAL')")
    public ResponseEntity<NotificacionDto> crear(@Valid @RequestBody CrearNotificacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notificacionService.crear(request));
    }

    @GetMapping("/notificaciones")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<BandejaNotificacionesResponse> obtenerMisNotificaciones(
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.ok(notificacionService.obtenerBandeja(principal.id()));
    }

    @PatchMapping("/notificaciones/{id}/leer")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<NotificacionDto> marcarLeida(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.ok(notificacionService.marcarComoLeida(id, principal.id()));
    }

    @PatchMapping("/notificaciones/leer-todas")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Integer>> marcarTodasLeidas(
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        int actualizadas = notificacionService.marcarTodasComoLeidas(principal.id());
        return ResponseEntity.ok(Map.of("actualizadas", actualizadas));
    }
}
