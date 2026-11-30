package com.belmonte.viajes.service;

import com.belmonte.common.exception.BusinessRuleException;
import com.belmonte.common.exception.ConflictException;
import com.belmonte.common.exception.ForbiddenOperationException;
import com.belmonte.common.exception.ResourceNotFoundException;
import com.belmonte.common.model.RolUsuario;
import com.belmonte.common.security.JwtUserPrincipal;
import com.belmonte.viajes.client.AuthUsersClient;
import com.belmonte.viajes.client.NotificacionesClient;
import com.belmonte.viajes.dto.ModificacionViajeResponse;
import com.belmonte.viajes.dto.SolicitarModificacionRequest;
import com.belmonte.viajes.model.EstadoModificacion;
import com.belmonte.viajes.model.EstadoViaje;
import com.belmonte.viajes.model.ModificacionViaje;
import com.belmonte.viajes.model.Viaje;
import com.belmonte.viajes.repository.ModificacionViajeRepository;
import com.belmonte.viajes.repository.ViajeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ModificacionViajeService {

    private final ViajeRepository viajeRepository;
    private final ModificacionViajeRepository modificacionRepository;
    private final AuthUsersClient authUsersClient;
    private final NotificacionesClient notificacionesClient;

    public ModificacionViajeService(
            ViajeRepository viajeRepository,
            ModificacionViajeRepository modificacionRepository,
            AuthUsersClient authUsersClient,
            NotificacionesClient notificacionesClient
    ) {
        this.viajeRepository = viajeRepository;
        this.modificacionRepository = modificacionRepository;
        this.authUsersClient = authUsersClient;
        this.notificacionesClient = notificacionesClient;
    }

    @Transactional
    public ModificacionViajeResponse solicitarModificacion(Long viajeId, SolicitarModificacionRequest req, JwtUserPrincipal solicitante) {
        Viaje viaje = viajeRepository.findById(viajeId)
                .orElseThrow(() -> new ResourceNotFoundException("Viaje no encontrado con ID: " + viajeId));

        if (!viaje.getSolicitanteId().equals(solicitante.id())) {
            throw new ForbiddenOperationException("Solo el solicitante dueño puede pedir modificaciones de este viaje");
        }
        if (viaje.getEstado() != EstadoViaje.PENDIENTE && viaje.getEstado() != EstadoViaje.ASIGNADO) {
            throw new ConflictException("Solo se pueden modificar viajes en estado PENDIENTE o ASIGNADO");
        }
        if (modificacionRepository.existsByViajeIdAndEstado(viajeId, EstadoModificacion.PENDIENTE)) {
            throw new ConflictException("Este viaje ya tiene una solicitud de modificación pendiente");
        }
        if ((req.nuevoDestinoDireccion() == null || req.nuevoDestinoDireccion().isBlank())
                && req.nuevaFechaViaje() == null
                && req.nuevaHoraPartida() == null
                && (req.nuevoNumeroVuelo() == null || req.nuevoNumeroVuelo().isBlank())) {
            throw new BusinessRuleException("Debe indicar al menos un campo a modificar");
        }

        ModificacionViaje mod = new ModificacionViaje();
        mod.setViaje(viaje);
        mod.setSolicitadaPorId(solicitante.id());
        mod.setNuevoDestinoDireccion(req.nuevoDestinoDireccion() != null && !req.nuevoDestinoDireccion().isBlank() ? req.nuevoDestinoDireccion().trim() : null);
        mod.setNuevoDestinoLat(req.nuevoDestinoLat());
        mod.setNuevoDestinoLng(req.nuevoDestinoLng());
        mod.setNuevaFechaViaje(req.nuevaFechaViaje());
        mod.setNuevaHoraPartida(req.nuevaHoraPartida());
        mod.setNuevoNumeroVuelo(req.nuevoNumeroVuelo() != null && !req.nuevoNumeroVuelo().isBlank() ? req.nuevoNumeroVuelo().trim().toUpperCase() : null);
        mod.setMotivo(req.motivo() != null ? req.motivo().trim() : null);
        mod.setEstado(EstadoModificacion.PENDIENTE);

        ModificacionViaje guardada = modificacionRepository.save(mod);

        authUsersClient.listarPorRol(RolUsuario.ADMINISTRADOR).forEach(admin ->
                notificacionesClient.enviar(
                        admin.id(),
                        viaje.getId(),
                        "Nueva solicitud de modificación",
                        "El pasajero solicitó modificar el viaje " + viaje.getCodigo() + ".",
                        "MODIFICACION_SOLICITADA"
                )
        );

        return ModificacionViajeResponse.from(guardada);
    }

    @Transactional(readOnly = true)
    public List<ModificacionViajeResponse> listarPendientes() {
        return modificacionRepository.findByEstadoWithViaje(EstadoModificacion.PENDIENTE)
                .stream()
                .map(ModificacionViajeResponse::from)
                .toList();
    }

    @Transactional
    public ModificacionViajeResponse aprobar(Long modificacionId, JwtUserPrincipal admin) {
        ModificacionViaje mod = modificacionRepository.findById(modificacionId)
                .orElseThrow(() -> new ResourceNotFoundException("Modificación no encontrada con ID: " + modificacionId));
        if (mod.getEstado() != EstadoModificacion.PENDIENTE) {
            throw new ConflictException("La solicitud de modificación ya fue resuelta");
        }

        Viaje viaje = mod.getViaje();
        if (mod.getNuevoDestinoDireccion() != null) {
            viaje.setDestinoDireccion(mod.getNuevoDestinoDireccion());
        }
        if (mod.getNuevoDestinoLat() != null && mod.getNuevoDestinoLng() != null) {
            viaje.setDestinoLat(mod.getNuevoDestinoLat());
            viaje.setDestinoLng(mod.getNuevoDestinoLng());
        }
        if (mod.getNuevaFechaViaje() != null) {
            viaje.setFechaViaje(mod.getNuevaFechaViaje());
        }
        if (mod.getNuevaHoraPartida() != null) {
            viaje.setHoraPartida(mod.getNuevaHoraPartida());
        }
        if (mod.getNuevoNumeroVuelo() != null) {
            viaje.setNumeroVuelo(mod.getNuevoNumeroVuelo());
        }
        viajeRepository.save(viaje);

        mod.setEstado(EstadoModificacion.APROBADA);
        mod.setRevisadaPorId(admin.id());
        mod.setResueltaEn(Instant.now());
        ModificacionViaje guardada = modificacionRepository.save(mod);

        notificacionesClient.enviar(
                viaje.getSolicitanteId(),
                viaje.getId(),
                "Modificación aprobada",
                "Tu modificación del viaje " + viaje.getCodigo() + " fue aprobada y aplicada.",
                "MODIFICACION_APROBADA"
        );
        if (viaje.getConductorId() != null) {
            notificacionesClient.enviar(
                    viaje.getConductorId(),
                    viaje.getId(),
                    "Itinerario actualizado",
                    "Se aprobó una modificación para el viaje asignado " + viaje.getCodigo() + ".",
                    "MODIFICACION_APROBADA"
            );
        }

        return ModificacionViajeResponse.from(guardada);
    }

    @Transactional
    public ModificacionViajeResponse rechazar(Long modificacionId, JwtUserPrincipal admin) {
        ModificacionViaje mod = modificacionRepository.findById(modificacionId)
                .orElseThrow(() -> new ResourceNotFoundException("Modificación no encontrada con ID: " + modificacionId));
        if (mod.getEstado() != EstadoModificacion.PENDIENTE) {
            throw new ConflictException("La solicitud de modificación ya fue resuelta");
        }

        // Regla de negocio: al rechazar la modificación, el viaje original permanece intacto
        mod.setEstado(EstadoModificacion.RECHAZADA);
        mod.setRevisadaPorId(admin.id());
        mod.setResueltaEn(Instant.now());
        ModificacionViaje guardada = modificacionRepository.save(mod);

        Viaje viaje = mod.getViaje();
        notificacionesClient.enviar(
                viaje.getSolicitanteId(),
                viaje.getId(),
                "Modificación rechazada",
                "Tu solicitud de modificación para el viaje " + viaje.getCodigo() + " fue rechazada. El viaje original se mantiene vigente.",
                "MODIFICACION_RECHAZADA"
        );

        return ModificacionViajeResponse.from(guardada);
    }
}
