package com.belmonte.viajes.config;

import com.belmonte.viajes.model.UbicacionReferencia;
import com.belmonte.viajes.repository.UbicacionReferenciaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("!test")
public class ViajesDataSeeder implements CommandLineRunner {

    private final UbicacionReferenciaRepository ubicacionRepository;

    public ViajesDataSeeder(UbicacionReferenciaRepository ubicacionRepository) {
        this.ubicacionRepository = ubicacionRepository;
    }

    @Override
    public void run(String... args) {
        List<UbicacionReferencia> catalogo = List.of(
                new UbicacionReferencia("Aeropuerto Arturo Merino Benítez", "Armando Cortínez Ote. 1704, Pudahuel", new BigDecimal("-33.3929000"), new BigDecimal("-70.7858000"), "Aeropuerto"),
                new UbicacionReferencia("Hotel W Santiago", "Isidora Goyenechea 3000, Las Condes", new BigDecimal("-33.4146000"), new BigDecimal("-70.6000000"), "Hotel"),
                new UbicacionReferencia("Costanera Center", "Av. Andrés Bello 2425, Providencia", new BigDecimal("-33.4172000"), new BigDecimal("-70.6067000"), "Corporativo"),
                new UbicacionReferencia("DuocUC San Joaquín", "Av. Vicuña Mackenna 4917, San Joaquín", new BigDecimal("-33.5001000"), new BigDecimal("-70.6166000"), "Sede"),
                new UbicacionReferencia("Plaza de Maipú", "Av. Pajaritos 2045, Maipú", new BigDecimal("-33.5106000"), new BigDecimal("-70.7573000"), "Urbano"),
                new UbicacionReferencia("Parque Empresarial ENEA", "Av. Américo Vespucio 1301, Pudahuel", new BigDecimal("-33.4310000"), new BigDecimal("-70.7689000"), "Corporativo"),
                new UbicacionReferencia("Hotel Mandarin Oriental", "Av. Presidente Kennedy 4601, Las Condes", new BigDecimal("-33.4018000"), new BigDecimal("-70.5778000"), "Hotel"),
                new UbicacionReferencia("Estación Central", "Av. Libertador Bernardo O'Higgins 3170, Santiago", new BigDecimal("-33.4519000"), new BigDecimal("-70.6791000"), "Transporte")
        );

        for (UbicacionReferencia u : catalogo) {
            if (!ubicacionRepository.existsByNombreIgnoreCase(u.getNombre())) {
                ubicacionRepository.save(u);
            }
        }
    }
}
