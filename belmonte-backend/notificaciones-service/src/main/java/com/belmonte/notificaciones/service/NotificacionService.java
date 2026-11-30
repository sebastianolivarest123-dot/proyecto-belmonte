package com.belmonte.notificaciones.service;

import com.belmonte.common.exception.ForbiddenOperationException;
import com.belmonte.common.exception.ResourceNotFoundException;
import com.belmonte.notificaciones.dto.BandejaNotificacionesResponse;
import com.belmonte.notificaciones.dto.CrearNotificacionRequest;
import com.belmonte.notificaciones.dto.NotificacionDto;
import com.belmonte.notificaciones.model.Notificacion;
import com.belmonte.notificaciones.repository.NotificacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;

    public NotificacionService(NotificacionRepository notificacionRepository) {
        this.notificacionRepository = notificacionRepository;
    }

    @Transactional
    public NotificacionDto crear(CrearNotificacionRequest request) {
        Notificacion notificacion = new Notificacion(
                request.usuarioDestinoId(),
                request.viajeId(),
                request.titulo().trim(),
                request.mensaje().trim(),
                request.tipo()
        );
        return NotificacionDto.from(notificacionRepository.save(notificacion));
    }

    @Transactional(readOnly = true)
    public BandejaNotificacionesResponse obtenerBandeja(Long usuarioId) {
        List<NotificacionDto> lista = notificacionRepository
                .findByUsuarioDestinoIdOrderByCreadaEnDescIdDesc(usuarioId)
                .stream()
                .map(NotificacionDto::from)
                .toList();
        long noLeidas = notificacionRepository.countByUsuarioDestinoIdAndLeidaFalse(usuarioId);
        return new BandejaNotificacionesResponse(noLeidas, lista);
    }

    @Transactional
    public NotificacionDto marcarComoLeida(Long notificacionId, Long usuarioId) {
        Notificacion notificacion = notificacionRepository.findById(notificacionId)
                .orElseThrow(() -> new ResourceNotFoundException("Notificación no encontrada con ID: " + notificacionId));

        if (!notificacion.getUsuarioDestinoId().equals(usuarioId)) {
            throw new ForbiddenOperationException("No puedes modificar notificaciones de otro usuario");
        }

        notificacion.setLeida(true);
        return NotificacionDto.from(notificacionRepository.save(notificacion));
    }

    @Transactional
    public int marcarTodasComoLeidas(Long usuarioId) {
        return notificacionRepository.marcarTodasComoLeidas(usuarioId);
    }
}
