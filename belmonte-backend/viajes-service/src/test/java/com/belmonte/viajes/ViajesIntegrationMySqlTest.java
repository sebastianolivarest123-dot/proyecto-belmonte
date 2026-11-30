package com.belmonte.viajes;

import com.belmonte.common.model.RolUsuario;
import com.belmonte.common.security.JwtService;
import com.belmonte.common.security.JwtUserPrincipal;
import com.belmonte.viajes.client.AuthUsersClient;
import com.belmonte.viajes.client.NotificacionesClient;
import com.belmonte.viajes.dto.*;
import com.belmonte.viajes.model.EstadoViaje;
import com.belmonte.viajes.model.Viaje;
import com.belmonte.viajes.repository.ModificacionViajeRepository;
import com.belmonte.viajes.repository.ViajeRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ViajesIntegrationMySqlTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private ViajeRepository viajeRepository;
    @Autowired private ModificacionViajeRepository modificacionRepository;
    @Autowired private JwtService jwtService;

    @MockitoBean private AuthUsersClient authUsersClient;
    @MockitoBean private NotificacionesClient notificacionesClient;

    private String tokenSolicitante;
    private String tokenAdmin;
    private String tokenConductor1;
    private String tokenConductor2;

    @BeforeEach
    void setUp() {
        modificacionRepository.deleteAll();
        viajeRepository.deleteAll();

        tokenSolicitante = "Bearer " + jwtService.generateToken(new JwtUserPrincipal(10L, "pasajero@belmonte.com", "Camila Soto", RolUsuario.SOLICITANTE));
        tokenAdmin = "Bearer " + jwtService.generateToken(new JwtUserPrincipal(1L, "admin@belmonte.com", "Admin Belmonte", RolUsuario.ADMINISTRADOR));
        tokenConductor1 = "Bearer " + jwtService.generateToken(new JwtUserPrincipal(20L, "seb@belmonte.com", "Sebastián Olivares", RolUsuario.CONDUCTOR));
        tokenConductor2 = "Bearer " + jwtService.generateToken(new JwtUserPrincipal(21L, "ver@belmonte.com", "Verónica Espinosa", RolUsuario.CONDUCTOR));

        UsuarioRemotoDto c1 = new UsuarioRemotoDto(20L, "Sebastián", "Olivares", "Sebastián Olivares", "seb@belmonte.com", "+56981112201", RolUsuario.CONDUCTOR, true);
        UsuarioRemotoDto c2 = new UsuarioRemotoDto(21L, "Verónica", "Espinosa", "Verónica Espinosa", "ver@belmonte.com", "+56981112202", RolUsuario.CONDUCTOR, true);
        when(authUsersClient.listarPorRol(RolUsuario.ADMINISTRADOR)).thenReturn(List.of(
                new UsuarioRemotoDto(1L, "Admin", "Belmonte", "Admin Belmonte", "admin@belmonte.com", "+56990000001", RolUsuario.ADMINISTRADOR, true)
        ));
        when(authUsersClient.listarConductores()).thenReturn(List.of(c1, c2));
        when(authUsersClient.obtenerUsuarioPorId(20L)).thenReturn(Optional.of(c1));
        when(authUsersClient.obtenerUsuarioPorId(21L)).thenReturn(Optional.of(c2));
    }

    @Test
    void cicloCompletoTrasladoConMySqlRealGeorreferenciacionVueloYModificaciones() throws Exception {
        LocalDate hoy = LocalDate.now();
        CrearViajeRequest req = new CrearViajeRequest(
                "Camila Soto",
                "+56972223301",
                hoy,
                LocalTime.of(10, 30),
                "Aeropuerto Arturo Merino Benítez",
                new BigDecimal("-33.3929000"),
                new BigDecimal("-70.7858000"),
                "Hotel W Santiago",
                new BigDecimal("-33.4146000"),
                new BigDecimal("-70.6000000"),
                "LA 531",
                2,
                "Equipaje corporativo"
        );

        // 1. Crear viaje -> PENDIENTE persistido en MySQL
        MvcResult crearRes = mockMvc.perform(post("/api/v1/viajes")
                        .header("Authorization", tokenSolicitante)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.numeroVuelo").value("LA 531"))
                .andExpect(jsonPath("$.origen.lat").value(-33.3929))
                .andExpect(jsonPath("$.destino.lng").value(-70.6))
                .andReturn();

        JsonNode viajeJson = objectMapper.readTree(crearRes.getResponse().getContentAsString());
        Long viajeId = viajeJson.get("id").asLong();

        Viaje enBd = viajeRepository.findById(viajeId).orElseThrow();
        assertThat(enBd.getNumeroVuelo()).isEqualTo("LA 531");
        assertThat(enBd.getOrigenLat()).isEqualByComparingTo("-33.3929000");

        // 2. Admin filtra por fecha y consulta resumen
        mockMvc.perform(get("/api/v1/viajes")
                        .param("fecha", hoy.toString())
                        .header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/v1/viajes/resumen")
                        .param("fecha", hoy.toString())
                        .header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendientes").value(1));

        // 3. Admin asigna conductor 1 -> ASIGNADO
        mockMvc.perform(put("/api/v1/viajes/{id}/asignar", viajeId)
                        .header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AsignarConductorRequest(20L, null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ASIGNADO"))
                .andExpect(jsonPath("$.conductor.nombreCompleto").value("Sebastián Olivares"));

        // 4. Conductores disponibles a esa hora excluyen al conductor 1
        mockMvc.perform(get("/api/v1/viajes/conductores-disponibles")
                        .param("fecha", hoy.toString())
                        .param("hora", "10:30")
                        .header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(21));

        // 5. Admin reasigna conductor 2 -> ASIGNADO con Verónica Espinosa
        mockMvc.perform(put("/api/v1/viajes/{id}/asignar", viajeId)
                        .header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AsignarConductorRequest(21L, null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conductor.nombreCompleto").value("Verónica Espinosa"));

        // 6. Pasajero solicita modificación y Admin la aprueba -> actualiza destino y vuelo en MySQL
        SolicitarModificacionRequest modReq = new SolicitarModificacionRequest(
                "Costanera Center", new BigDecimal("-33.4172000"), new BigDecimal("-70.6067000"),
                hoy, LocalTime.of(11, 0), "LA 800", "Cambio de reunión"
        );
        MvcResult modRes = mockMvc.perform(post("/api/v1/viajes/{id}/modificaciones", viajeId)
                        .header("Authorization", tokenSolicitante)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(modReq)))
                .andExpect(status().isCreated())
                .andReturn();
        Long modId = objectMapper.readTree(modRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/v1/modificaciones/{id}/aprobar", modId)
                        .header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADA"));

        Viaje modificadoEnBd = viajeRepository.findById(viajeId).orElseThrow();
        assertThat(modificadoEnBd.getDestinoDireccion()).isEqualTo("Costanera Center");
        assertThat(modificadoEnBd.getNumeroVuelo()).isEqualTo("LA 800");

        // 7. Conductor 2 consulta viajes del día (soloHoy=true), inicia (EN_CURSO) y finaliza (FINALIZADO)
        mockMvc.perform(get("/api/v1/viajes/conductor")
                        .param("soloHoy", "true")
                        .header("Authorization", tokenConductor2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Conductor 1 (ya reasignado) NO puede iniciar (403)
        mockMvc.perform(patch("/api/v1/viajes/{id}/iniciar", viajeId)
                        .header("Authorization", tokenConductor1))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/v1/viajes/{id}/iniciar", viajeId)
                        .header("Authorization", tokenConductor2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_CURSO"))
                .andExpect(jsonPath("$.iniciadoEn").isNotEmpty());

        mockMvc.perform(patch("/api/v1/viajes/{id}/finalizar", viajeId)
                        .header("Authorization", tokenConductor2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADO"))
                .andExpect(jsonPath("$.finalizadoEn").isNotEmpty());

        assertThat(viajeRepository.findById(viajeId).orElseThrow().getEstado()).isEqualTo(EstadoViaje.FINALIZADO);
    }

    @Test
    void inicioPorQrYRechazoModificacionConservaViajeOriginalEnMySql() throws Exception {
        LocalDate manana = LocalDate.now().plusDays(1);
        CrearViajeRequest req = new CrearViajeRequest(
                "Camila Soto", null, manana, LocalTime.of(14, 0),
                "DuocUC San Joaquín", new BigDecimal("-33.5001000"), new BigDecimal("-70.6166000"),
                "Plaza de Maipú", new BigDecimal("-33.5106000"), new BigDecimal("-70.7573000"),
                null, 1, null
        );
        MvcResult res = mockMvc.perform(post("/api/v1/viajes")
                        .header("Authorization", tokenSolicitante)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        Long viajeId = json.get("id").asLong();
        String qrToken = json.get("qrToken").asText();

        // Asignar conductor
        mockMvc.perform(put("/api/v1/viajes/{id}/asignar", viajeId)
                        .header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AsignarConductorRequest(20L, null, null))))
                .andExpect(status().isOk());

        // Solicitar modificación y rechazarla -> destino original debe permanecer intacto
        MvcResult modRes = mockMvc.perform(post("/api/v1/viajes/{id}/modificaciones", viajeId)
                        .header("Authorization", tokenSolicitante)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new SolicitarModificacionRequest("Otro Lugar", null, null, null, null, null, "Prueba"))))
                .andExpect(status().isCreated())
                .andReturn();
        Long modId = objectMapper.readTree(modRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/v1/modificaciones/{id}/rechazar", modId)
                        .header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RECHAZADA"));

        assertThat(viajeRepository.findById(viajeId).orElseThrow().getDestinoDireccion()).isEqualTo("Plaza de Maipú");

        // Iniciar mediante QR único del viaje
        mockMvc.perform(post("/api/v1/viajes/iniciar-qr")
                        .header("Authorization", tokenSolicitante)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new IniciarQrRequest(qrToken))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_CURSO"));
    }
}
