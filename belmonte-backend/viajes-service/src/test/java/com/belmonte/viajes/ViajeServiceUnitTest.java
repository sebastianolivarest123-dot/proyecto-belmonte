package com.belmonte.viajes;

import com.belmonte.common.exception.ConflictException;
import com.belmonte.common.exception.ForbiddenOperationException;
import com.belmonte.common.model.RolUsuario;
import com.belmonte.common.security.JwtUserPrincipal;
import com.belmonte.viajes.client.AuthUsersClient;
import com.belmonte.viajes.client.NotificacionesClient;
import com.belmonte.viajes.dto.AsignarConductorRequest;
import com.belmonte.viajes.dto.UsuarioRemotoDto;
import com.belmonte.viajes.dto.ViajeResponse;
import com.belmonte.viajes.model.EstadoViaje;
import com.belmonte.viajes.model.Viaje;
import com.belmonte.viajes.repository.ModificacionViajeRepository;
import com.belmonte.viajes.repository.ViajeRepository;
import com.belmonte.viajes.service.ViajeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ViajeServiceUnitTest {

    @Mock private ViajeRepository viajeRepository;
    @Mock private ModificacionViajeRepository modificacionRepository;
    @Mock private AuthUsersClient authUsersClient;
    @Mock private NotificacionesClient notificacionesClient;

    private ViajeService viajeService;

    @BeforeEach
    void setUp() {
        viajeService = new ViajeService(viajeRepository, modificacionRepository, authUsersClient, notificacionesClient);
    }

    @Test
    void noPermiteFinalizarViajeQueNoEstaEnCurso() {
        Viaje viaje = buildViaje(1L, EstadoViaje.ASIGNADO, 20L);
        when(viajeRepository.findById(1L)).thenReturn(Optional.of(viaje));

        JwtUserPrincipal conductor = new JwtUserPrincipal(20L, "c@b.com", "Sebastián", RolUsuario.CONDUCTOR);
        assertThatThrownBy(() -> viajeService.finalizarViaje(1L, conductor))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void noPermiteIniciarViajeDeOtroConductor() {
        Viaje viaje = buildViaje(1L, EstadoViaje.ASIGNADO, 20L);
        when(viajeRepository.findById(1L)).thenReturn(Optional.of(viaje));

        JwtUserPrincipal otroConductor = new JwtUserPrincipal(99L, "otro@b.com", "Otro", RolUsuario.CONDUCTOR);
        assertThatThrownBy(() -> viajeService.iniciarViaje(1L, otroConductor))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    @Test
    void reasignacionNotificaConductorAnteriorNuevoYPasajero() {
        Viaje viaje = buildViaje(1L, EstadoViaje.ASIGNADO, 20L);
        when(viajeRepository.findById(1L)).thenReturn(Optional.of(viaje));
        when(viajeRepository.existeConflictoHorarioConductor(eq(21L), any(), any(), eq(1L))).thenReturn(false);
        when(authUsersClient.obtenerUsuarioPorId(21L)).thenReturn(Optional.of(
                new UsuarioRemotoDto(21L, "Verónica", "Espinosa", "Verónica Espinosa", "ver@b.com", "+56981112202", RolUsuario.CONDUCTOR, true)
        ));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(inv -> inv.getArgument(0));
        when(modificacionRepository.existsByViajeIdAndEstado(eq(1L), any())).thenReturn(false);

        ViajeResponse res = viajeService.asignarOReasignarConductor(1L, new AsignarConductorRequest(21L, null, null));

        assertThat(res.estado()).isEqualTo(EstadoViaje.ASIGNADO);
        assertThat(res.conductor().id()).isEqualTo(21L);
        assertThat(res.conductor().nombreCompleto()).isEqualTo("Verónica Espinosa");
        verify(notificacionesClient).enviar(eq(20L), eq(1L), anyString(), anyString(), eq("VIAJE_REASIGNADO"));
        verify(notificacionesClient).enviar(eq(21L), eq(1L), anyString(), anyString(), eq("VIAJE_ASIGNADO"));
        verify(notificacionesClient).enviar(eq(10L), eq(1L), anyString(), anyString(), eq("VIAJE_REASIGNADO"));
    }

    private Viaje buildViaje(Long id, EstadoViaje estado, Long conductorId) {
        Viaje v = new Viaje();
        v.setId(id);
        v.setCodigo("V-0001");
        v.setSolicitanteId(10L);
        v.setConductorId(conductorId);
        v.setNombreConductor("Sebastián Olivares");
        v.setNombrePasajero("Camila Soto");
        v.setFechaViaje(LocalDate.now());
        v.setHoraPartida(LocalTime.of(10, 30));
        v.setOrigenDireccion("Aeropuerto AMB");
        v.setOrigenLat(new BigDecimal("-33.3929000"));
        v.setOrigenLng(new BigDecimal("-70.7858000"));
        v.setDestinoDireccion("Hotel W");
        v.setDestinoLat(new BigDecimal("-33.4146000"));
        v.setDestinoLng(new BigDecimal("-70.6000000"));
        v.setEstado(estado);
        return v;
    }
}
