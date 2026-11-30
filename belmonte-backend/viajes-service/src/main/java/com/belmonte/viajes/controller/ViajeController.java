package com.belmonte.viajes.controller;

import com.belmonte.common.security.JwtUserPrincipal;
import com.belmonte.viajes.dto.*;
import com.belmonte.viajes.model.EstadoViaje;
import com.belmonte.viajes.service.ViajeService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ViajeController {

    private final ViajeService viajeService;

    public ViajeController(ViajeService viajeService) {
        this.viajeService = viajeService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("service", "viajes-service", "status", "UP"));
    }

    @PostMapping("/viajes")
    @PreAuthorize("hasRole('SOLICITANTE')")
    public ResponseEntity<ViajeResponse> crear(
            @Valid @RequestBody CrearViajeRequest request,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(viajeService.crearViaje(request, principal));
    }

    @GetMapping("/viajes/mios")
    @PreAuthorize("hasRole('SOLICITANTE')")
    public ResponseEntity<List<ViajeResponse>> misViajes(
            @RequestParam(required = false) EstadoViaje estado,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.ok(viajeService.listarMisViajes(principal.id(), estado));
    }

    @GetMapping("/viajes/conductor")
    @PreAuthorize("hasRole('CONDUCTOR')")
    public ResponseEntity<List<ViajeResponse>> viajesConductor(
            @RequestParam(defaultValue = "false") boolean soloHoy,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) EstadoViaje estado,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.ok(viajeService.listarViajesConductor(principal.id(), soloHoy, fecha, estado));
    }

    @GetMapping("/viajes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<ViajeResponse>> listarTodosAdmin(
            @RequestParam(required = false) EstadoViaje estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) Long conductorId
    ) {
        return ResponseEntity.ok(viajeService.listarViajesAdmin(estado, fecha, conductorId));
    }

    @GetMapping("/viajes/resumen")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ResumenFlotaResponse> resumenFlota(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        return ResponseEntity.ok(viajeService.obtenerResumenFlota(fecha));
    }

    @GetMapping("/viajes/conductores-disponibles")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<UsuarioRemotoDto>> conductoresDisponibles(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime hora,
            @RequestParam(required = false) Long excluirViajeId
    ) {
        return ResponseEntity.ok(viajeService.listarConductoresDisponibles(fecha, hora, excluirViajeId));
    }

    @GetMapping("/viajes/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ViajeResponse> detalle(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.ok(viajeService.obtenerDetalle(id, principal));
    }

    @PutMapping("/viajes/{id}/asignar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ViajeResponse> asignarConductor(
            @PathVariable Long id,
            @Valid @RequestBody AsignarConductorRequest request
    ) {
        return ResponseEntity.ok(viajeService.asignarOReasignarConductor(id, request));
    }

    @PutMapping("/viajes/{id}/rechazar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ViajeResponse> rechazar(@PathVariable Long id) {
        return ResponseEntity.ok(viajeService.rechazarViaje(id));
    }

    @PatchMapping("/viajes/{id}/iniciar")
    @PreAuthorize("hasRole('CONDUCTOR')")
    public ResponseEntity<ViajeResponse> iniciar(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.ok(viajeService.iniciarViaje(id, principal));
    }

    @PatchMapping("/viajes/{id}/finalizar")
    @PreAuthorize("hasRole('CONDUCTOR')")
    public ResponseEntity<ViajeResponse> finalizar(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.ok(viajeService.finalizarViaje(id, principal));
    }

    @PostMapping("/viajes/iniciar-qr")
    @PreAuthorize("hasRole('SOLICITANTE')")
    public ResponseEntity<ViajeResponse> iniciarPorQr(
            @Valid @RequestBody IniciarQrRequest request,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.ok(viajeService.iniciarPorQr(request, principal));
    }
}
