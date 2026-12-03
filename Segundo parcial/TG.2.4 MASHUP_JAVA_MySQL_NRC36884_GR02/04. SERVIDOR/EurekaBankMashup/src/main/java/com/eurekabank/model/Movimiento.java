package com.eurekabank.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Operacion registrada sobre una cuenta (tabla movimientos). */
@Entity
@Table(name = "movimientos")
public class Movimiento {

    public static final String DEPOSITO = "DEPOSITO";
    public static final String RETIRO = "RETIRO";
    public static final String PAGO_QR_SALIDA = "PAGO_QR_SALIDA";
    public static final String PAGO_QR_ENTRADA = "PAGO_QR_ENTRADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Long idMovimiento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cuenta", nullable = false)
    private Cuenta cuenta;

    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    private LocalDateTime fecha;

    @Column(length = 255)
    private String descripcion;

    @Column(name = "saldo_resultante", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoResultante;

    public Movimiento() {
    }

    /** Crea un movimiento ya asociado a su cuenta (lo usan los servicios). */
    public static Movimiento de(Cuenta cuenta, String tipo, BigDecimal valor,
                                String descripcion, BigDecimal saldoResultante) {
        Movimiento m = new Movimiento();
        m.cuenta = cuenta;
        m.tipo = tipo;
        m.valor = valor;
        m.descripcion = descripcion;
        m.saldoResultante = saldoResultante;
        return m;
    }

    @PrePersist
    public void antesDeGuardar() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }

    /** Los ingresos suman al saldo; los egresos restan. */
    public boolean isIngreso() {
        return DEPOSITO.equals(tipo) || PAGO_QR_ENTRADA.equals(tipo);
    }

    public Long getIdMovimiento() { return idMovimiento; }
    public Cuenta getCuenta() { return cuenta; }
    public void setCuenta(Cuenta cuenta) { this.cuenta = cuenta; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getSaldoResultante() { return saldoResultante; }
    public void setSaldoResultante(BigDecimal saldoResultante) { this.saldoResultante = saldoResultante; }
}
