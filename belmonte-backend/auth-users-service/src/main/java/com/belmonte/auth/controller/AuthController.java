package com.belmonte.auth.controller;

import com.belmonte.auth.dto.AuthResponse;
import com.belmonte.auth.dto.LoginRequest;
import com.belmonte.auth.dto.RegisterRequest;
import com.belmonte.auth.dto.UsuarioDto;
import com.belmonte.auth.service.AuthService;
import com.belmonte.common.security.JwtUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioDto> me(@AuthenticationPrincipal JwtUserPrincipal principal) {
        return ResponseEntity.ok(authService.obtenerPerfil(principal.id()));
    }
}
