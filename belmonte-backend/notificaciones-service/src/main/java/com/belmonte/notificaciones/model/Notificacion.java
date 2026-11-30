package com.belmonte.notificaciones.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "notificaciones",
        indexes = @Index(name = "idx_notif_usuario_leida", columnList = "usuario_destino_id, leida, creada_en")
)
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_destino_id", nullable = false)
    private Long usuarioDestinoId;

    @Column(name = "viaje_id")
    private Long viajeId;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String mensaje;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TipoNotificacion tipo;

    @Column(nullable = false)
    private boolean leida = false;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private Instant creadaEn;

    public Notificacion() {
    }

    public Notificacion(Long usuarioDestinoId, Long viajeId, String titulo, String mensaje, TipoNotificacion tipo) {
        this.usuarioDestinoId = usuarioDestinoId;
        this.viajeId = viajeId;
        this.titulo = titulo;
        this.mensaje = mensaje;
        this.tipo = tipo;
        this.leida = false;
    }

    @PrePersist
    void onCreate() {
        this.creadaEn = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioDestinoId() { return usuarioDestinoId; }
    public void setUsuarioDestinoId(Long usuarioDestinoId) { this.usuarioDestinoId = usuarioDestinoId; }
    public Long getViajeId() { return viajeId; }
    public void setViajeId(Long viajeId) { this.viajeId = viajeId; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public TipoNotificacion getTipo() { return tipo; }
    public void setTipo(TipoNotificacion tipo) { this.tipo = tipo; }
    public boolean isLeida() { return leida; }
    public void setLeida(boolean leida) { this.leida = leida; }
    public Instant getCreadaEn() { return creadaEn; }
    public void setCreadaEn(Instant creadaEn) { this.creadaEn = creadaEn; }
}
