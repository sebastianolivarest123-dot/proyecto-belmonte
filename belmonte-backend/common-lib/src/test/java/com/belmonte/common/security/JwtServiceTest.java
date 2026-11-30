package com.belmonte.common.security;

import com.belmonte.common.model.RolUsuario;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET = "TestSecretKeyBelmonte2026MustBeAtLeast32BytesLong!!";

    @Test
    void generaYValidaTokenConTodosLosClaims() {
        JwtService jwtService = new JwtService(SECRET, 3600_000L);
        JwtUserPrincipal principal = new JwtUserPrincipal(42L, "driver@belmonte.com", "Sebastián Olivares", RolUsuario.CONDUCTOR);

        String token = jwtService.generateToken(principal);
        Optional<JwtUserPrincipal> parsed = jwtService.parseToken(token);

        assertThat(parsed).isPresent();
        assertThat(parsed.get().id()).isEqualTo(42L);
        assertThat(parsed.get().correo()).isEqualTo("driver@belmonte.com");
        assertThat(parsed.get().nombreCompleto()).isEqualTo("Sebastián Olivares");
        assertThat(parsed.get().rol()).isEqualTo(RolUsuario.CONDUCTOR);
    }

    @Test
    void rechazaTokenConFirmaInvalida() {
        JwtService emisor = new JwtService(SECRET, 3600_000L);
        JwtService otro = new JwtService("OtraClaveTotalmenteDistintaDeAlMenos32Bytes123456!!", 3600_000L);

        String token = emisor.generateToken(new JwtUserPrincipal(1L, "a@b.com", "Admin", RolUsuario.ADMINISTRADOR));

        assertThat(otro.parseToken(token)).isEmpty();
    }

    @Test
    void rechazaTokenExpirado() {
        JwtService jwtService = new JwtService(SECRET, -1000L);
        String token = jwtService.generateToken(new JwtUserPrincipal(1L, "a@b.com", "Admin", RolUsuario.ADMINISTRADOR));

        assertThat(jwtService.parseToken(token)).isEmpty();
    }
}
