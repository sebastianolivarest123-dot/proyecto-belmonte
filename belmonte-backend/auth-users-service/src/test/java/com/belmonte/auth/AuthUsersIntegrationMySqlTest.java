package com.belmonte.auth;

import com.belmonte.auth.dto.LoginRequest;
import com.belmonte.auth.dto.RegisterRequest;
import com.belmonte.auth.model.Usuario;
import com.belmonte.auth.repository.UsuarioRepository;
import com.belmonte.common.model.RolUsuario;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthUsersIntegrationMySqlTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDb() {
        usuarioRepository.deleteAll();
    }

    @Test
    void flujoCompletoRegistroLoginPerfilYAutorizacionEnMySqlReal() throws Exception {
        // 1. Registro persistido realmente en MySQL con BCrypt
        RegisterRequest register = new RegisterRequest(
                "Camila", "Soto", "camila.test@belmonte.com", "+56999887766", LocalDate.of(1996, 2, 14), "Secreto2026"
        );
        MvcResult regResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.rol").value("SOLICITANTE"))
                .andReturn();

        JsonNode regJson = objectMapper.readTree(regResult.getResponse().getContentAsString());
        String tokenSolicitante = regJson.get("token").asText();

        Usuario persisted = usuarioRepository.findByCorreoIgnoreCase("camila.test@belmonte.com").orElseThrow();
        assertThat(persisted.getPasswordHash()).isNotEqualTo("Secreto2026");
        assertThat(passwordEncoder.matches("Secreto2026", persisted.getPasswordHash())).isTrue();
        assertThat(persisted.getFechaNacimiento()).isEqualTo(LocalDate.of(1996, 2, 14));

        // 2. Registro duplicado devuelve 409 Conflict
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isConflict());

        // 3. Login correcto devuelve 200 y JWT
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("camila.test@belmonte.com", "Secreto2026"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.nombreCompleto").value("Camila Soto"));

        // 4. /me requiere token (401 sin token, 200 con token)
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + tokenSolicitante))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("camila.test@belmonte.com"));

        // 5. Solicitante NO puede listar conductores (403 Forbidden)
        mockMvc.perform(get("/api/v1/usuarios/conductores")
                        .header("Authorization", "Bearer " + tokenSolicitante))
                .andExpect(status().isForbidden());

        // 6. Admin SÍ puede listar conductores persistidos en MySQL
        usuarioRepository.save(new Usuario("Admin", "Belmonte", "admin.test@belmonte.com", "+56900000001", null, passwordEncoder.encode("admin123"), RolUsuario.ADMINISTRADOR));
        usuarioRepository.save(new Usuario("Sebastián", "Olivares", "seb.test@belmonte.com", "+56981112201", null, passwordEncoder.encode("seb123"), RolUsuario.CONDUCTOR));

        MvcResult adminLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin.test@belmonte.com", "admin123"))))
                .andExpect(status().isOk())
                .andReturn();
        String tokenAdmin = objectMapper.readTree(adminLogin.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(get("/api/v1/usuarios/conductores")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombreCompleto").value("Sebastián Olivares"));

        // 7. Validación de campos devuelve 400 con fieldErrors
        RegisterRequest invalid = new RegisterRequest("", "", "correo-invalido", null, null, "123");
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.correo").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors.contrasena").isNotEmpty());
    }
}
