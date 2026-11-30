package com.belmonte.gateway.controller;

import com.belmonte.gateway.service.GatewayRoutingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class GatewayProxyController {

    private final GatewayRoutingService routingService;

    public GatewayProxyController(GatewayRoutingService routingService) {
        this.routingService = routingService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "service", "api-gateway",
                "status", "UP",
                "routes", Map.of(
                        "auth-users-service", "/api/v1/auth/**, /api/v1/usuarios/**",
                        "viajes-service", "/api/v1/viajes/**, /api/v1/modificaciones/**, /api/v1/ubicaciones/**",
                        "notificaciones-service", "/api/v1/notificaciones/**"
                )
        ));
    }

    @RequestMapping(
            value = {"/auth/**", "/usuarios/**", "/viajes", "/viajes/**", "/modificaciones/**", "/ubicaciones", "/ubicaciones/**", "/notificaciones", "/notificaciones/**"},
            method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.DELETE}
    )
    public ResponseEntity<byte[]> proxy(
            HttpServletRequest request,
            @RequestBody(required = false) byte[] body
    ) {
        HttpMethod method = HttpMethod.valueOf(request.getMethod());
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        MediaType contentType = request.getContentType() != null ? MediaType.parseMediaType(request.getContentType()) : null;
        return routingService.forward(method, request.getRequestURI(), request.getQueryString(), authHeader, contentType, body);
    }
}
