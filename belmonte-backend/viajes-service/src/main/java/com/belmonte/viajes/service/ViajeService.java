package com.belmonte.viajes.service;

import com.belmonte.common.exception.BusinessRuleException;
import com.belmonte.common.exception.ConflictException;
import com.belmonte.common.exception.ForbiddenOperationException;
import com.belmonte.common.exception.ResourceNotFoundException;
import com.belmonte.common.model.RolUsuario;
import com.belmonte.common.security.JwtUserPrincipal;
import com.belmonte.viajes.client.AuthUsersClient;
import com.belmonte.viajes.client.NotificacionesClient;
import com.belmonte.viajes.dto.*;
import com.belmonte.viajes.model.EstadoModificacion;
import com.belmonte.viajes.model.EstadoViaje;
import com.belmonte.viajes.model.Viaje;
import com.belmonte.viajes.repository.ModificacionViajeRepository;
import com.belmonte.viajes.repository.ViajeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ViajeService {

    private final ViajeRepository viajeRepository;
    private final ModificacionViajeRepository modificacionRepository;
    private final AuthUsersClient authUsersClient;
    private final NotificacionesClient notificacionesClient;

    public ViajeService(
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
    public ViajeResponse crearViaje(CrearViajeRequest req, JwtUserPrincipal principal) {
        Viaje viaje = new Viaje();
        viaje.setSolicitanteId(principal.id());
        String pasajero = (req.nombrePasajero() != null && !req.nombrePasajero().isBlank())
                ? req.nombrePasajero().trim()
                : principal.nombreCompleto();
        viaje.setNombrePasajero(pasajero);
        viaje.setTelefonoPasajero(req.telefonoPasajero() != null ? req.telefonoPasajero().trim() : null);
        viaje.setFechaViaje(req.fechaViaje());
        viaje.setHoraPartida(req.horaPartida());
        viaje.setOrigenDireccion(req.origenDireccion().trim());
        viaje.setOrigenLat(req.origenLat());
        viaje.setOrigenLng(req.origenLng());
        viaje.setDestinoDireccion(req.destinoDireccion().trim());
        viaje.setDestinoLat(req.destinoLat());
        viaje.setDestinoLng(req.destinoLng());
        viaje.setNumeroVuelo(req.numeroVuelo() != null && !req.numeroVuelo().isBlank() ? req.numeroVuelo().trim().toUpperCase() : null);
        viaje.setCantidadPasajeros(req.cantidadPasajeros());
        viaje.setObservaciones(req.observaciones() != null && !req.observaciones().isBlank() ? req.observaciones().trim() : null);
        viaje.setEstado(EstadoViaje.PENDIENTE);

        Viaje guardado = viajeRepository.save(viaje);
        guardado.setCodigo(String.format("V-%04d", guardado.getId()));
        guardado = viajeRepository.save(guardado);

        final Long viajeId = guardado.getId();
        final String codigo = guardado.getCodigo();
        final String destino = guardado.getDestinoDireccion();
        authUsersClient.listarPorRol(RolUsuario.ADMINISTRADOR).forEach(admin ->
                notificacionesClient.enviar(
                        admin.id(),
                        viajeId,
                        "Nueva solicitud de traslado",
                        "Solicitud " + codigo + " hacia " + destino + " pendiente de asignación.",
                        "SOLICITUD_CREADA"
                )
        );

        return toResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<ViajeResponse> listarMisViajes(Long solicitanteId, EstadoViaje estado) {
        List<Viaje> viajes = (estado == null)
                ? viajeRepository.findBySolicitanteIdOrderByFechaViajeDescHoraPartidaDescIdDesc(solicitanteId)
                : viajeRepository.findBySolicitanteIdAndEstadoOrderByFechaViajeDescHoraPartidaDescIdDesc(solicitanteId, estado);
        return viajes.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ViajeResponse> listarViajesConductor(Long conductorId, boolean soloHoy, LocalDate fecha, EstadoViaje estado) {
        LocalDate fechaFiltro = soloHoy ? LocalDate.now() : fecha;
        List<Viaje> viajes;
        if (fechaFiltro != null && estado != null) {
            viajes = viajeRepository.findByConductorIdAndFechaViajeAndEstadoOrderByHoraPartidaAsc(conductorId, fechaFiltro, estado);
        } else if (fechaFiltro != null) {
            viajes = viajeRepository.findByConductorIdAndFechaViajeOrderByHoraPartidaAsc(conductorId, fechaFiltro);
        } else if (estado != null) {
            viajes = viajeRepository.findByConductorIdAndEstadoOrderByFechaViajeAscHoraPartidaAsc(conductorId, estado);
        } else {
            viajes = viajeRepository.findByConductorIdOrderByFechaViajeAscHoraPartidaAsc(conductorId);
        }
        return viajes.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ViajeResponse> listarViajesAdmin(EstadoViaje estado, LocalDate fecha, Long conductorId) {
        return viajeRepository.buscarConFiltros(estado, fecha, conductorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResumenFlotaResponse obtenerResumenFlota(LocalDate fecha) {
        List<Viaje> viajes = viajeRepository.buscarConFiltros(null, fecha, null);
        long pendientes = viajes.stream().filter(v -> v.getEstado() == EstadoViaje.PENDIENTE).count();
        long asignados = viajes.stream().filter(v -> v.getEstado() == EstadoViaje.ASIGNADO).count();
        long enCurso = viajes.stream().filter(v -> v.getEstado() == EstadoViaje.EN_CURSO).count();
        long finalizados = viajes.stream().filter(v -> v.getEstado() == EstadoViaje.FINALIZADO).count();
        long rechazados = viajes.stream().filter(v -> v.getEstado() == EstadoViaje.RECHAZADO).count();
        return new ResumenFlotaResponse(viajes.size(), pendientes, asignados, enCurso, finalizados, rechazados);
    }

    @Transactional(readOnly = true)
    public List<UsuarioRemotoDto> listarConductoresDisponibles(LocalDate fecha, LocalTime hora, Long excluirViajeId) {
        List<UsuarioRemotoDto> conductores = authUsersClient.listarConductores();
        Set<Long> ocupados = new HashSet<>(viajeRepository.findConductoresOcupados(fecha, hora, excluirViajeId));
        return conductores.stream()
                .filter(c -> !ocupados.contains(c.id()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ViajeResponse obtenerDetalle(Long viajeId, JwtUserPrincipal principal) {
        Viaje viaje = findViajeOrThrow(viajeId);
        boolean autorizado = principal.rol() == RolUsuario.ADMINISTRADOR
                || viaje.getSolicitanteId().equals(principal.id())
                || (viaje.getConductorId() != null && viaje.getConductorId().equals(principal.id()));
        if (!autorizado) {
            throw new ForbiddenOperationException("No tienes permiso para consultar el detalle de este viaje");
        }
        return toResponse(viaje);
    }

    @Transactional
    public ViajeResponse asignarOReasignarConductor(Long viajeId, AsignarConductorRequest req) {
        Viaje viaje = findViajeOrThrow(viajeId);
        if (viaje.getEstado() != EstadoViaje.PENDIENTE && viaje.getEstado() != EstadoViaje.ASIGNADO) {
            throw new ConflictException("Solo se puede asignar o reasignar conductor en viajes PENDIENTE o ASIGNADO");
        }

        if (viajeRepository.existeConflictoHorarioConductor(req.conductorId(), viaje.getFechaViaje(), viaje.getHoraPartida(), viaje.getId())) {
            throw new ConflictException("El conductor seleccionado ya tiene otro traslado asignado en la misma fecha y hora");
        }

        String nombreConductor = req.nombreConductor();
        String telefonoConductor = req.telefonoConductor();
        Optional<UsuarioRemotoDto> conductorRemoto = authUsersClient.obtenerUsuarioPorId(req.conductorId());
        if (conductorRemoto.isPresent()) {
            UsuarioRemotoDto c = conductorRemoto.get();
            if (c.rol() != RolUsuario.CONDUCTOR) {
                throw new BusinessRuleException("El usuario seleccionado no tiene rol CONDUCTOR");
            }
            nombreConductor = c.nombreCompleto();
            telefonoConductor = c.telefono();
        } else if (nombreConductor == null || nombreConductor.isBlank()) {
            nombreConductor = "Conductor #" + req.conductorId();
        }

        Long conductorAnterior = viaje.getConductorId();
        boolean esReasignacion = viaje.getEstado() == EstadoViaje.ASIGNADO && conductorAnterior != null;

        viaje.setConductorId(req.conductorId());
        viaje.setNombreConductor(nombreConductor);
        viaje.setTelefonoConductor(telefonoConductor);
        viaje.setEstado(EstadoViaje.ASIGNADO);

        Viaje actualizado = viajeRepository.save(viaje);

        if (esReasignacion && !conductorAnterior.equals(req.conductorId())) {
            notificacionesClient.enviar(
                    conductorAnterior,
                    actualizado.getId(),
                    "Traslado reasignado",
                    "El viaje " + actualizado.getCodigo() + " fue reasignado a otro conductor.",
                    "VIAJE_REASIGNADO"
            );
            notificacionesClient.enviar(
                    req.conductorId(),
                    actualizado.getId(),
                    "Nuevo viaje asignado",
                    "Se te asignó el viaje " + actualizado.getCodigo() + " hacia " + actualizado.getDestinoDireccion() + ".",
                    "VIAJE_ASIGNADO"
            );
            notificacionesClient.enviar(
                    actualizado.getSolicitanteId(),
                    actualizado.getId(),
                    "Conductor actualizado",
                    "Tu viaje " + actualizado.getCodigo() + " fue reasignado al conductor " + nombreConductor + ".",
                    "VIAJE_REASIGNADO"
            );
        } else {
            notificacionesClient.enviar(
                    req.conductorId(),
                    actualizado.getId(),
                    "Nuevo viaje asignado",
                    "Tienes asignado el viaje " + actualizado.getCodigo() + " el " + actualizado.getFechaViaje() + " a las " + actualizado.getHoraPartida() + ".",
                    "VIAJE_ASIGNADO"
            );
            notificacionesClient.enviar(
                    actualizado.getSolicitanteId(),
                    actualizado.getId(),
                    "Viaje aprobado y asignado",
                    "Tu traslado " + actualizado.getCodigo() + " fue asignado al conductor " + nombreConductor + ".",
                    "VIAJE_ASIGNADO"
            );
        }

        return toResponse(actualizado);
    }

    @Transactional
    public ViajeResponse rechazarViaje(Long viajeId) {
        Viaje viaje = findViajeOrThrow(viajeId);
        if (viaje.getEstado() != EstadoViaje.PENDIENTE) {
            throw new ConflictException("Solo se pueden rechazar solicitudes en estado PENDIENTE");
        }
        viaje.setEstado(EstadoViaje.RECHAZADO);
        Viaje actualizado = viajeRepository.save(viaje);

        notificacionesClient.enviar(
                actualizado.getSolicitanteId(),
                actualizado.getId(),
                "Solicitud rechazada",
                "Tu solicitud de viaje " + actualizado.getCodigo() + " fue rechazada por administración.",
                "VIAJE_RECHAZADO"
        );
        return toResponse(actualizado);
    }

    @Transactional
    public ViajeResponse iniciarViaje(Long viajeId, JwtUserPrincipal conductor) {
        Viaje viaje = findViajeOrThrow(viajeId);
        if (viaje.getConductorId() == null || !viaje.getConductorId().equals(conductor.id())) {
            throw new ForbiddenOperationException("Solo el conductor asignado puede iniciar este traslado");
        }
        if (viaje.getEstado() != EstadoViaje.ASIGNADO) {
            throw new ConflictException("Solo se puede iniciar un viaje en estado ASIGNADO");
        }

        viaje.setEstado(EstadoViaje.EN_CURSO);
        viaje.setIniciadoEn(Instant.now());
        Viaje actualizado = viajeRepository.save(viaje);

        notificacionesClient.enviar(
                actualizado.getSolicitanteId(),
                actualizado.getId(),
                "Tu viaje ha iniciado",
                "El conductor " + actualizado.getNombreConductor() + " inició el viaje " + actualizado.getCodigo() + ".",
                "VIAJE_INICIADO"
        );
        return toResponse(actualizado);
    }

    @Transactional
    public ViajeResponse finalizarViaje(Long viajeId, JwtUserPrincipal conductor) {
        Viaje viaje = findViajeOrThrow(viajeId);
        if (viaje.getConductorId() == null || !viaje.getConductorId().equals(conductor.id())) {
            throw new ForbiddenOperationException("Solo el conductor asignado puede finalizar este traslado");
        }
        if (viaje.getEstado() != EstadoViaje.EN_CURSO) {
            throw new ConflictException("Solo se puede finalizar un viaje que se encuentra EN_CURSO");
        }

        viaje.setEstado(EstadoViaje.FINALIZADO);
        viaje.setFinalizadoEn(Instant.now());
        Viaje actualizado = viajeRepository.save(viaje);

        notificacionesClient.enviar(
                actualizado.getSolicitanteId(),
                actualizado.getId(),
                "Viaje finalizado",
                "Tu traslado " + actualizado.getCodigo() + " ha finalizado con éxito.",
                "VIAJE_FINALIZADO"
        );
        return toResponse(actualizado);
    }

    @Transactional
    public ViajeResponse iniciarPorQr(IniciarQrRequest req, JwtUserPrincipal solicitante) {
        String raw = req.qrToken().trim();
        Viaje viaje;
        if ("belmonte://iniciar_carrera".equalsIgnoreCase(raw)) {
            viaje = viajeRepository.findBySolicitanteIdAndEstadoOrderByFechaViajeDescHoraPartidaDescIdDesc(
                    solicitante.id(), EstadoViaje.ASIGNADO
            ).stream().findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró un viaje ASIGNADO para iniciar"));
        } else {
            viaje = viajeRepository.findByQrToken(raw)
                    .orElseThrow(() -> new ResourceNotFoundException("Código QR inválido o viaje no encontrado"));
        }

        if (!viaje.getSolicitanteId().equals(solicitante.id())) {
            throw new ForbiddenOperationException("Este código QR no corresponde a un viaje de tu cuenta");
        }
        if (viaje.getEstado() != EstadoViaje.ASIGNADO) {
            throw new ConflictException("El viaje debe estar en estado ASIGNADO para iniciar mediante QR");
        }

        viaje.setEstado(EstadoViaje.EN_CURSO);
        viaje.setIniciadoEn(Instant.now());
        Viaje actualizado = viajeRepository.save(viaje);

        notificacionesClient.enviar(
                actualizado.getConductorId(),
                actualizado.getId(),
                "Viaje iniciado por pasajero",
                "El pasajero escaneó el QR del viaje " + actualizado.getCodigo() + ". Traslado EN CURSO.",
                "VIAJE_INICIADO"
        );
        return toResponse(actualizado);
    }

    private Viaje findViajeOrThrow(Long viajeId) {
        return viajeRepository.findById(viajeId)
                .orElseThrow(() -> new ResourceNotFoundException("Viaje no encontrado con ID: " + viajeId));
    }

    private ViajeResponse toResponse(Viaje v) {
        boolean tieneMod = modificacionRepository.existsByViajeIdAndEstado(v.getId(), EstadoModificacion.PENDIENTE);
        return ViajeResponse.from(v, tieneMod);
    }
}
