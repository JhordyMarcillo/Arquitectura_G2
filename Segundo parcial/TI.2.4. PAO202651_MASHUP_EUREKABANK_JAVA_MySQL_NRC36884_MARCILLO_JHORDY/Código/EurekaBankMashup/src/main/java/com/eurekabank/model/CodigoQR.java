package com.eurekabank.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "codigos_qr")
public class CodigoQR {

    /** Contenido del QR: EUREKABANK|PAY|token */
    public static final String PREFIJO = "EUREKABANK|PAY|";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_qr")
    private Long idQr;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_establecimiento", nullable = false)
    private Establecimiento establecimiento;

    /** UUID aleatorio: el QR no lleva cuentas, saldos ni datos sensibles. */
    @Column(name = "token", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String token;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "ACTIVO";

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_expiracion")
    private LocalDateTime fechaExpiracion;

    public Long getIdQr() { return idQr; }
    public Establecimiento getEstablecimiento() { return establecimiento; }
    public void setEstablecimiento(Establecimiento establecimiento) { this.establecimiento = establecimiento; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }

    public String getContenido() { return PREFIJO + token; }

    /** Vigente: activo y sin expirar. */
    public boolean isVigente() {
        return "ACTIVO".equals(estado)
                && (fechaExpiracion == null || fechaExpiracion.isAfter(LocalDateTime.now()));
    }
}
