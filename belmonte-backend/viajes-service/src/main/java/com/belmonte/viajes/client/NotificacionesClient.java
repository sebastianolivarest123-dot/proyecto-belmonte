package com.belmonte.viajes.client;

import com.belmonte.common.security.JwtAuthenticationFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

@Component
public class NotificacionesClient {

    private static final Logger log = LoggerFactory.getLogger(NotificacionesClient.class);

    private final RestClient restClient;
    private final String internalKey;

    public NotificacionesClient(
            @Value("${belmonte.services.notificaciones-url:http://localhost:8083}") String notifBaseUrl,
            @Value("${belmonte.internal.service-key:belmonte-internal-microservices-key-2026}") String internalKey
    ) {
        this.restClient = RestClient.builder().baseUrl(notifBaseUrl).build();
        this.internalKey = internalKey;
    }

    public void enviar(Long usuarioDestinoId, Long viajeId, String titulo, String mensaje, String tipo) {
        if (usuarioDestinoId == null) {
            return;
        }
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("usuarioDestinoId", usuarioDestinoId);
            payload.put("viajeId", viajeId);
            payload.put("titulo", titulo);
            payload.put("mensaje", mensaje);
            payload.put("tipo", tipo);

            restClient.post()
                    .uri("/api/v1/notificaciones")
                    .header(JwtAuthenticationFilter.INTERNAL_KEY_HEADER, internalKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.warn("No se pudo enviar notificación [{}] a usuario {}: {}", tipo, usuarioDestinoId, ex.getMessage());
        }
    }
}
