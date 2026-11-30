package com.belmonte.gateway.service;

import com.belmonte.common.exception.ApiErrorResponse;
import com.belmonte.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;

@Service
public class GatewayRoutingService {

    private final String authServiceUrl;
    private final String viajesServiceUrl;
    private final String notificacionesServiceUrl;
    private final RestClient restClient;

    public GatewayRoutingService(
            @Value("${belmonte.services.auth-url:http://localhost:8081}") String authServiceUrl,
            @Value("${belmonte.services.viajes-url:http://localhost:8082}") String viajesServiceUrl,
            @Value("${belmonte.services.notificaciones-url:http://localhost:8083}") String notificacionesServiceUrl
    ) {
        this.authServiceUrl = authServiceUrl;
        this.viajesServiceUrl = viajesServiceUrl;
        this.notificacionesServiceUrl = notificacionesServiceUrl;
        this.restClient = RestClient.builder().build();
    }

    public String resolveTargetBaseUrl(String path) {
        if (path.startsWith("/api/v1/auth") || path.startsWith("/api/v1/usuarios")) {
            return authServiceUrl;
        }
        if (path.startsWith("/api/v1/viajes") || path.startsWith("/api/v1/modificaciones") || path.startsWith("/api/v1/ubicaciones")) {
            return viajesServiceUrl;
        }
        if (path.startsWith("/api/v1/notificaciones")) {
            return notificacionesServiceUrl;
        }
        throw new ResourceNotFoundException("Ruta no registrada en API Gateway: " + path);
    }

    public ResponseEntity<byte[]> forward(
            HttpMethod method,
            String path,
            String queryString,
            String authorizationHeader,
            MediaType contentType,
            byte[] body
    ) {
        String baseUrl = resolveTargetBaseUrl(path);
        String fullUrl = baseUrl + path + (queryString != null && !queryString.isBlank() ? "?" + queryString : "");

        try {
            RestClient.RequestBodySpec spec = restClient.method(method).uri(URI.create(fullUrl));
            if (authorizationHeader != null && !authorizationHeader.isBlank()) {
                spec.header(HttpHeaders.AUTHORIZATION, authorizationHeader);
            }
            if (contentType != null) {
                spec.contentType(contentType);
            }
            if (body != null && body.length > 0 && method != HttpMethod.GET && method != HttpMethod.DELETE) {
                spec.body(body);
            }

            return spec.exchange((req, res) -> {
                HttpHeaders responseHeaders = new HttpHeaders();
                MediaType respContentType = res.getHeaders().getContentType();
                if (respContentType != null) {
                    responseHeaders.setContentType(respContentType);
                }
                byte[] respBytes = res.getBody().readAllBytes();
                return ResponseEntity.status(res.getStatusCode()).headers(responseHeaders).body(respBytes);
            });
        } catch (RestClientException ex) {
            ApiErrorResponse error = ApiErrorResponse.of(
                    HttpStatus.SERVICE_UNAVAILABLE.value(),
                    HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase(),
                    "El microservicio de destino no se encuentra disponible temporalmente",
                    path
            );
            String json = "{\"status\":503,\"error\":\"Service Unavailable\",\"message\":\"" + error.message() + "\",\"path\":\"" + path + "\"}";
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(json.getBytes());
        }
    }
}
