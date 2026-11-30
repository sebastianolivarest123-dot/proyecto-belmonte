package com.belmonte.viajes.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(
        name = "modificaciones_viaje",
        indexes = @Index(name = "idx_mod_viaje_estado", columnList = "viaje_id, estado")
)
public class ModificacionViaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "viaje_id", nullable = false)
    private Viaje viaje;

    @Column(name = "solicitada_por_id", nullable = false)
    private Long solicitadaPorId;

    @Column(name = "revisada_por_id")
    private Long revisadaPorId;

    @Column(name = "nuevo_destino_direccion", length = 255)
    private String nuevoDestinoDireccion;

    @Column(name = "nuevo_destino_lat", precision = 10, scale = 7)
    private BigDecimal nuevoDestinoLat;

    @Column(name = "nuevo_destino_lng", precision = 10, scale = 7)
    private BigDecimal nuevoDestinoLng;

    @Column(name = "nueva_fecha_viaje")
    private LocalDate nuevaFechaViaje;

    @Column(name = "nueva_hora_partida")
    private LocalTime nuevaHoraPartida;

    @Column(name = "nuevo_numero_vuelo", length = 30)
    private String nuevoNumeroVuelo;

    @Column(length = 255)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoModificacion estado = EstadoModificacion.PENDIENTE;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private Instant creadaEn;

    @Column(name = "resuelta_en")
    private Instant resueltaEn;

    public ModificacionViaje() {
    }

    @PrePersist
    void onCreate() {
        this.creadaEn = Instant.now();
        if (this.estado == null) {
            this.estado = EstadoModificacion.PENDIENTE;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Viaje getViaje() { return viaje; }
    public void setViaje(Viaje viaje) { this.viaje = viaje; }
    public Long getSolicitadaPorId() { return solicitadaPorId; }
    public void setSolicitadaPorId(Long solicitadaPorId) { this.solicitadaPorId = solicitadaPorId; }
    public Long getRevisadaPorId() { return revisadaPorId; }
    public void setRevisadaPorId(Long revisadaPorId) { this.revisadaPorId = revisadaPorId; }
    public String getNuevoDestinoDireccion() { return nuevoDestinoDireccion; }
    public void setNuevoDestinoDireccion(String nuevoDestinoDireccion) { this.nuevoDestinoDireccion = nuevoDestinoDireccion; }
    public BigDecimal getNuevoDestinoLat() { return nuevoDestinoLat; }
    public void setNuevoDestinoLat(BigDecimal nuevoDestinoLat) { this.nuevoDestinoLat = nuevoDestinoLat; }
    public BigDecimal getNuevoDestinoLng() { return nuevoDestinoLng; }
    public void setNuevoDestinoLng(BigDecimal nuevoDestinoLng) { this.nuevoDestinoLng = nuevoDestinoLng; }
    public LocalDate getNuevaFechaViaje() { return nuevaFechaViaje; }
    public void setNuevaFechaViaje(LocalDate nuevaFechaViaje) { this.nuevaFechaViaje = nuevaFechaViaje; }
    public LocalTime getNuevaHoraPartida() { return nuevaHoraPartida; }
    public void setNuevaHoraPartida(LocalTime nuevaHoraPartida) { this.nuevaHoraPartida = nuevaHoraPartida; }
    public String getNuevoNumeroVuelo() { return nuevoNumeroVuelo; }
    public void setNuevoNumeroVuelo(String nuevoNumeroVuelo) { this.nuevoNumeroVuelo = nuevoNumeroVuelo; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public EstadoModificacion getEstado() { return estado; }
    public void setEstado(EstadoModificacion estado) { this.estado = estado; }
    public Instant getCreadaEn() { return creadaEn; }
    public Instant getResueltaEn() { return resueltaEn; }
    public void setResueltaEn(Instant resueltaEn) { this.resueltaEn = resueltaEn; }
}
