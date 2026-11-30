package com.belmonte.auth;

import com.belmonte.auth.dto.AuthResponse;
import com.belmonte.auth.dto.LoginRequest;
import com.belmonte.auth.dto.RegisterRequest;
import com.belmonte.auth.model.Usuario;
import com.belmonte.auth.repository.UsuarioRepository;
import com.belmonte.auth.service.AuthService;
import com.belmonte.common.exception.ConflictException;
import com.belmonte.common.exception.UnauthorizedException;
import com.belmonte.common.model.RolUsuario;
import com.belmonte.common.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceUnitTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        jwtService = new JwtService("BelmonteUnitTestSecretKeyWithMoreThan32BytesLength!", 3600_000L);
        authService = new AuthService(usuarioRepository, passwordEncoder, jwtService);
    }

    @Test
    void registrarHasheaContrasenaYRetornaJwt() {
        when(usuarioRepository.existsByCorreoIgnoreCase("nuevo@belmonte.com")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        RegisterRequest req = new RegisterRequest("Ana", "Pérez", "Nuevo@Belmonte.com", "+56911112222", LocalDate.of(1995, 5, 10), "claveSegura1");
        AuthResponse res = authService.registrar(req);

        assertThat(res.token()).isNotBlank();
        assertThat(res.tipo()).isEqualTo("Bearer");
        assertThat(res.usuario().correo()).isEqualTo("nuevo@belmonte.com");
        assertThat(res.usuario().rol()).isEqualTo(RolUsuario.SOLICITANTE);
    }

    @Test
    void registrarLanzaConflictSiCorreoYaExiste() {
        when(usuarioRepository.existsByCorreoIgnoreCase("existe@belmonte.com")).thenReturn(true);

        RegisterRequest req = new RegisterRequest("Ana", "Pérez", "existe@belmonte.com", null, null, "claveSegura1");
        assertThatThrownBy(() -> authService.registrar(req))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void loginFallaConContrasenaIncorrecta() {
        Usuario u = new Usuario("Ana", "Pérez", "ana@belmonte.com", null, null, passwordEncoder.encode("correcta123"), RolUsuario.SOLICITANTE);
        u.setId(5L);
        when(usuarioRepository.findByCorreoIgnoreCase("ana@belmonte.com")).thenReturn(Optional.of(u));

        assertThatThrownBy(() -> authService.login(new LoginRequest("ana@belmonte.com", "incorrecta")))
                .isInstanceOf(UnauthorizedException.class);
    }
}
