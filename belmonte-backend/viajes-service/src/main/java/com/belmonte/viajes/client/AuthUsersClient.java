package com.belmonte.viajes.client;

import com.belmonte.common.model.RolUsuario;
import com.belmonte.common.security.JwtAuthenticationFilter;
import com.belmonte.viajes.dto.UsuarioRemotoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class AuthUsersClient {

    private static final Logger log = LoggerFactory.getLogger(AuthUsersClient.class);

    private final RestClient restClient;
    private final String internalKey;

    public AuthUsersClient(
            @Value("${belmonte.services.auth-url:http://localhost:8081}") String authBaseUrl,
            @Value("${belmonte.internal.service-key:belmonte-internal-microservices-key-2026}") String internalKey
    ) {
        this.restClient = RestClient.builder().baseUrl(authBaseUrl).build();
        this.internalKey = internalKey;
    }

    public List<UsuarioRemotoDto> listarConductores() {
        return listarPorRol(RolUsuario.CONDUCTOR);
    }

    public List<UsuarioRemotoDto> listarPorRol(RolUsuario rol) {
        try {
            List<UsuarioRemotoDto> result = restClient.get()
                    .uri("/api/v1/usuarios/por-rol/{rol}", rol.name())
                    .header(JwtAuthenticationFilter.INTERNAL_KEY_HEADER, internalKey)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return result != null ? result : Collections.emptyList();
        } catch (Exception ex) {
            log.warn("No se pudo consultar usuarios con rol {} en auth-users-service: {}", rol, ex.getMessage());
            return Collections.emptyList();
        }
    }

    public Optional<UsuarioRemotoDto> obtenerUsuarioPorId(Long id) {
        try {
            UsuarioRemotoDto usuario = restClient.get()
                    .uri("/api/v1/usuarios/{id}", id)
                    .header(JwtAuthenticationFilter.INTERNAL_KEY_HEADER, internalKey)
                    .retrieve()
                    .body(UsuarioRemotoDto.class);
            return Optional.ofNullable(usuario);
        } catch (Exception ex) {
            log.warn("No se pudo consultar usuario {} en auth-users-service: {}", id, ex.getMessage());
            return Optional.empty();
        }
    }
}
