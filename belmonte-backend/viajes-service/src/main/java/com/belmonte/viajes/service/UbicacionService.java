package com.belmonte.viajes.service;

import com.belmonte.viajes.dto.UbicacionReferenciaDto;
import com.belmonte.viajes.repository.UbicacionReferenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UbicacionService {

    private final UbicacionReferenciaRepository ubicacionRepository;

    public UbicacionService(UbicacionReferenciaRepository ubicacionRepository) {
        this.ubicacionRepository = ubicacionRepository;
    }

    @Transactional(readOnly = true)
    public List<UbicacionReferenciaDto> listarTodas() {
        return ubicacionRepository.findAllByOrderByCategoriaAscNombreAsc()
                .stream()
                .map(UbicacionReferenciaDto::from)
                .toList();
    }
}
