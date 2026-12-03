package com.eurekabank.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "establecimientos")
public class Establecimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_establecimiento")
    private Long idEstablecimiento;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "ruc", nullable = false, unique = true, length = 20)
    private String ruc;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "correo", length = 120)
    private String correo;

    /** Cuenta comercial que recibe los pagos. */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cuenta_receptora", nullable = false, unique = true)
    private Cuenta cuentaReceptora;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "ACTIVO";

    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;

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

    public boolean isActivo() { return "ACTIVO".equals(estado); }
}
