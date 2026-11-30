package com.belmonte.gateway;

import com.belmonte.common.exception.ResourceNotFoundException;
import com.belmonte.gateway.service.GatewayRoutingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GatewayRoutingTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private GatewayRoutingService routingService;

    @Test
    void healthEndpointRespondeUp() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("api-gateway"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void resuelveCorrectamenteCadaPrefijoDeMicroservicio() {
        assertThat(routingService.resolveTargetBaseUrl("/api/v1/auth/login")).endsWith(":8081");
        assertThat(routingService.resolveTargetBaseUrl("/api/v1/usuarios/conductores")).endsWith(":8081");
        assertThat(routingService.resolveTargetBaseUrl("/api/v1/viajes/mios")).endsWith(":8082");
        assertThat(routingService.resolveTargetBaseUrl("/api/v1/modificaciones/pendientes")).endsWith(":8082");
        assertThat(routingService.resolveTargetBaseUrl("/api/v1/ubicaciones")).endsWith(":8082");
        assertThat(routingService.resolveTargetBaseUrl("/api/v1/notificaciones")).endsWith(":8083");

        assertThatThrownBy(() -> routingService.resolveTargetBaseUrl("/api/v1/desconocido"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
