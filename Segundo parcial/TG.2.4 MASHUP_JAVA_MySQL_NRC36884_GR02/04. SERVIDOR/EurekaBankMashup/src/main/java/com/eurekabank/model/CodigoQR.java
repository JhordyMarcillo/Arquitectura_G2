package com.eurekabank.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Identificador QR de un comercio (tabla codigos_qr).
 * El QR solo contiene "EUREKABANK|PAY|token": nunca numeros de cuenta ni saldos.
 */
@Entity
@Table(name = "codigos_qr")
public class CodigoQR {

    public static final String PREFIJO = "EUREKABANK|PAY|";
    public static final String ACTIVO = "ACTIVO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_qr")
    private Long idQR;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_establecimiento", nullable = false)
    private Establecimiento establecimiento;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, unique = true, length = 36)
    private String token;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_expiracion")
    private LocalDateTime fechaExpiracion;

    public CodigoQR() {
    }

    @PrePersist
    public void inicializarFecha() {
        fechaCreacion = LocalDateTime.now();
    }

    public boolean isExpirado() {
        return fechaExpiracion != null && fechaExpiracion.isBefore(LocalDateTime.now());
    }

    public String getContenido() {
        return PREFIJO + token;
    }

    public Long getIdQR() { return idQR; }
    public Establecimiento getEstablecimiento() { return establecimiento; }
    public void setEstablecimiento(Establecimiento establecimiento) { this.establecimiento = establecimiento; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }
}
