package com.belmonte.viajes.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(
        name = "viajes",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_viajes_codigo", columnNames = "codigo"),
                @UniqueConstraint(name = "uk_viajes_qr_token", columnNames = "qr_token")
        },
        indexes = {
                @Index(name = "idx_viajes_estado_fecha", columnList = "estado, fecha_viaje"),
                @Index(name = "idx_viajes_conductor_fecha", columnList = "conductor_id, fecha_viaje, hora_partida"),
                @Index(name = "idx_viajes_solicitante", columnList = "solicitante_id, fecha_viaje")
        }
)
public class Viaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String codigo;

    @Column(name = "solicitante_id", nullable = false)
    private Long solicitanteId;

    @Column(name = "conductor_id")
    private Long conductorId;

    @Column(name = "nombre_conductor", length = 150)
    private String nombreConductor;

    @Column(name = "telefono_conductor", length = 30)
    private String telefonoConductor;

    @Column(name = "nombre_pasajero", nullable = false, length = 150)
    private String nombrePasajero;

    @Column(name = "telefono_pasajero", length = 30)
    private String telefonoPasajero;

    @Column(name = "fecha_viaje", nullable = false)
    private LocalDate fechaViaje;

    @Column(name = "hora_partida", nullable = false)
    private LocalTime horaPartida;

    @Column(name = "origen_direccion", nullable = false, length = 255)
    private String origenDireccion;

    @Column(name = "origen_lat", nullable = false, precision = 10, scale = 7)
    private BigDecimal origenLat;

    @Column(name = "origen_lng", nullable = false, precision = 10, scale = 7)
    private BigDecimal origenLng;

    @Column(name = "destino_direccion", nullable = false, length = 255)
    private String destinoDireccion;

    @Column(name = "destino_lat", nullable = false, precision = 10, scale = 7)
    private BigDecimal destinoLat;

    @Column(name = "destino_lng", nullable = false, precision = 10, scale = 7)
    private BigDecimal destinoLng;

    @Column(name = "numero_vuelo", length = 30)
    private String numeroVuelo;

    @Column(name = "cantidad_pasajeros", nullable = false)
    private int cantidadPasajeros = 1;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoViaje estado = EstadoViaje.PENDIENTE;

    @Column(name = "qr_token", nullable = false, length = 80)
    private String qrToken;

    @Column(name = "iniciado_en")
    private Instant iniciadoEn;

    @Column(name = "finalizado_en")
    private Instant finalizadoEn;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;

    public Viaje() {
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.creadoEn = now;
        this.actualizadoEn = now;
        if (this.qrToken == null || this.qrToken.isBlank()) {
            this.qrToken = "belmonte://viaje/" + UUID.randomUUID();
        }
        if (this.codigo == null || this.codigo.isBlank()) {
            this.codigo = "V-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
        if (this.estado == null) {
            this.estado = EstadoViaje.PENDIENTE;
        }
    }

    @PreUpdate
    void onUpdate() {
        this.actualizadoEn = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Long getSolicitanteId() { return solicitanteId; }
    public void setSolicitanteId(Long solicitanteId) { this.solicitanteId = solicitanteId; }
    public Long getConductorId() { return conductorId; }
    public void setConductorId(Long conductorId) { this.conductorId = conductorId; }
    public String getNombreConductor() { return nombreConductor; }
    public void setNombreConductor(String nombreConductor) { this.nombreConductor = nombreConductor; }
    public String getTelefonoConductor() { return telefonoConductor; }
    public void setTelefonoConductor(String telefonoConductor) { this.telefonoConductor = telefonoConductor; }
    public String getNombrePasajero() { return nombrePasajero; }
    public void setNombrePasajero(String nombrePasajero) { this.nombrePasajero = nombrePasajero; }
    public String getTelefonoPasajero() { return telefonoPasajero; }
    public void setTelefonoPasajero(String telefonoPasajero) { this.telefonoPasajero = telefonoPasajero; }
    public LocalDate getFechaViaje() { return fechaViaje; }
    public void setFechaViaje(LocalDate fechaViaje) { this.fechaViaje = fechaViaje; }
    public LocalTime getHoraPartida() { return horaPartida; }
    public void setHoraPartida(LocalTime horaPartida) { this.horaPartida = horaPartida; }
    public String getOrigenDireccion() { return origenDireccion; }
    public void setOrigenDireccion(String origenDireccion) { this.origenDireccion = origenDireccion; }
    public BigDecimal getOrigenLat() { return origenLat; }
    public void setOrigenLat(BigDecimal origenLat) { this.origenLat = origenLat; }
    public BigDecimal getOrigenLng() { return origenLng; }
    public void setOrigenLng(BigDecimal origenLng) { this.origenLng = origenLng; }
    public String getDestinoDireccion() { return destinoDireccion; }
    public void setDestinoDireccion(String destinoDireccion) { this.destinoDireccion = destinoDireccion; }
    public BigDecimal getDestinoLat() { return destinoLat; }
    public void setDestinoLat(BigDecimal destinoLat) { this.destinoLat = destinoLat; }
    public BigDecimal getDestinoLng() { return destinoLng; }
    public void setDestinoLng(BigDecimal destinoLng) { this.destinoLng = destinoLng; }
    public String getNumeroVuelo() { return numeroVuelo; }
    public void setNumeroVuelo(String numeroVuelo) { this.numeroVuelo = numeroVuelo; }
    public int getCantidadPasajeros() { return cantidadPasajeros; }
    public void setCantidadPasajeros(int cantidadPasajeros) { this.cantidadPasajeros = cantidadPasajeros; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public EstadoViaje getEstado() { return estado; }
    public void setEstado(EstadoViaje estado) { this.estado = estado; }
    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    public Instant getIniciadoEn() { return iniciadoEn; }
    public void setIniciadoEn(Instant iniciadoEn) { this.iniciadoEn = iniciadoEn; }
    public Instant getFinalizadoEn() { return finalizadoEn; }
    public void setFinalizadoEn(Instant finalizadoEn) { this.finalizadoEn = finalizadoEn; }
    public Instant getCreadoEn() { return creadoEn; }
    public Instant getActualizadoEn() { return actualizadoEn; }
}
