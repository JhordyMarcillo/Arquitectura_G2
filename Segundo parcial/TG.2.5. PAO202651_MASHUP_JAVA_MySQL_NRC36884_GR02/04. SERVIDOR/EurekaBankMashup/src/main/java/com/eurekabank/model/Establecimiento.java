package com.eurekabank.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Comercio que recibe pagos QR (tabla establecimientos). */
@Entity
@Table(name = "establecimientos")
public class Establecimiento {

    public static final String ACTIVO = "ACTIVO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_establecimiento")
    private Long idEstablecimiento;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, unique = true, length = 20)
    private String ruc;

    @Column(length = 200)
    private String direccion;

    @Column(length = 20)
    private String telefono;

    @Column(length = 120)
    private String correo;

    /** Cuenta de EurekaBank donde se acreditan los pagos del comercio. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cuenta_receptora", nullable = false, unique = true)
    private Cuenta cuentaReceptora;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    public Establecimiento() {
    }

    public boolean estaActivo() {
        return ACTIVO.equals(estado);
    }

    public Long getIdEstablecimiento() { return idEstablecimiento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public Cuenta getCuentaReceptora() { return cuentaReceptora; }
    public void setCuentaReceptora(Cuenta cuentaReceptora) { this.cuentaReceptora = cuentaReceptora; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
