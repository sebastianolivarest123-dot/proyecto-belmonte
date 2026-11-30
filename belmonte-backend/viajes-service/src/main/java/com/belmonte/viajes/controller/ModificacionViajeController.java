package com.belmonte.viajes.controller;

import com.belmonte.common.security.JwtUserPrincipal;
import com.belmonte.viajes.dto.ModificacionViajeResponse;
import com.belmonte.viajes.dto.SolicitarModificacionRequest;
import com.belmonte.viajes.service.ModificacionViajeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ModificacionViajeController {

    private final ModificacionViajeService modificacionService;

    public ModificacionViajeController(ModificacionViajeService modificacionService) {
        this.modificacionService = modificacionService;
    }

    @PostMapping("/viajes/{viajeId}/modificaciones")
    @PreAuthorize("hasRole('SOLICITANTE')")
    public ResponseEntity<ModificacionViajeResponse> solicitar(
            @PathVariable Long viajeId,
            @Valid @RequestBody SolicitarModificacionRequest request,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(modificacionService.solicitarModificacion(viajeId, request, principal));
    }

    @GetMapping("/modificaciones/pendientes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<ModificacionViajeResponse>> listarPendientes() {
        return ResponseEntity.ok(modificacionService.listarPendientes());
    }

    @PutMapping("/modificaciones/{id}/aprobar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ModificacionViajeResponse> aprobar(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.ok(modificacionService.aprobar(id, principal));
    }

    @PutMapping("/modificaciones/{id}/rechazar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ModificacionViajeResponse> rechazar(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal
    ) {
        return ResponseEntity.ok(modificacionService.rechazar(id, principal));
    }
}
