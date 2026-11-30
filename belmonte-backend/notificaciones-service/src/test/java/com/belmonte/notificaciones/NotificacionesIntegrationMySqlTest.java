package com.belmonte.notificaciones;

import com.belmonte.common.model.RolUsuario;
import com.belmonte.common.security.JwtAuthenticationFilter;
import com.belmonte.common.security.JwtService;
import com.belmonte.common.security.JwtUserPrincipal;
import com.belmonte.notificaciones.dto.CrearNotificacionRequest;
import com.belmonte.notificaciones.model.TipoNotificacion;
import com.belmonte.notificaciones.repository.NotificacionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NotificacionesIntegrationMySqlTest {

    private static final String INTERNAL_KEY = "belmonte-internal-microservices-key-2026";

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private NotificacionRepository notificacionRepository;
    @Autowired private JwtService jwtService;

    @BeforeEach
    void cleanDb() {
        notificacionRepository.deleteAll();
    }

    @Test
    void creaConsultaYMarcaLeidasNotificacionesEnMySqlReal() throws Exception {
        String tokenUsuario10 = "Bearer " + jwtService.generateToken(new JwtUserPrincipal(10L, "u10@b.com", "Camila", RolUsuario.SOLICITANTE));
        String tokenUsuario99 = "Bearer " + jwtService.generateToken(new JwtUserPrincipal(99L, "u99@b.com", "Otro", RolUsuario.SOLICITANTE));

        // 1. Crear 2 notificaciones vía clave interna (como lo hace viajes-service)
        CrearNotificacionRequest n1 = new CrearNotificacionRequest(10L, 1L, "Viaje asignado", "Chofer asignado a V-0001", TipoNotificacion.VIAJE_ASIGNADO);
        CrearNotificacionRequest n2 = new CrearNotificacionRequest(10L, 1L, "Viaje iniciado", "Tu traslado V-0001 inició", TipoNotificacion.VIAJE_INICIADO);

        MvcResult r1 = mockMvc.perform(post("/api/v1/notificaciones")
                        .header(JwtAuthenticationFilter.INTERNAL_KEY_HEADER, INTERNAL_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(n1)))
                .andExpect(status().isCreated())
                .andReturn();
        Long id1 = objectMapper.readTree(r1.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/v1/notificaciones")
                        .header(JwtAuthenticationFilter.INTERNAL_KEY_HEADER, INTERNAL_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(n2)))
                .andExpect(status().isCreated());

        // 2. Sin autenticación -> 401
        mockMvc.perform(get("/api/v1/notificaciones"))
                .andExpect(status().isUnauthorized());

        // 3. Usuario 10 ve 2 no leídas
        mockMvc.perform(get("/api/v1/notificaciones")
                        .header("Authorization", tokenUsuario10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noLeidas").value(2))
                .andExpect(jsonPath("$.notificaciones.length()").value(2));

        // 4. Otro usuario no puede marcar como leída la notificación ajena -> 403
        mockMvc.perform(patch("/api/v1/notificaciones/{id}/leer", id1)
                        .header("Authorization", tokenUsuario99))
                .andExpect(status().isForbidden());

        // 5. Usuario 10 marca 1 como leída -> quedan 1 no leída
        mockMvc.perform(patch("/api/v1/notificaciones/{id}/leer", id1)
                        .header("Authorization", tokenUsuario10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leida").value(true));

        mockMvc.perform(get("/api/v1/notificaciones")
                        .header("Authorization", tokenUsuario10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noLeidas").value(1));

        // 6. Marcar todas como leídas -> quedan 0
        mockMvc.perform(patch("/api/v1/notificaciones/leer-todas")
                        .header("Authorization", tokenUsuario10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actualizadas").value(1));

        mockMvc.perform(get("/api/v1/notificaciones")
                        .header("Authorization", tokenUsuario10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noLeidas").value(0));
    }
}
