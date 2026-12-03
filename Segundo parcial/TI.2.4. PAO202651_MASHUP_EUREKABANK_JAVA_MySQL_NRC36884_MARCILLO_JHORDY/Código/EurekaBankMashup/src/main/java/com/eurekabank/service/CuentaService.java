package com.eurekabank.service;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Cuenta;
import com.eurekabank.model.Movimiento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Reglas de negocio de depósitos y retiros:
 * - el valor debe ser mayor que cero y con máximo 2 decimales,
 * - no se retira más que el saldo disponible,
 * - no se operan cuentas inactivas,
 * - cada operación queda registrada en movimientos, en la misma transacción.
 */
public class CuentaService {

    public static final BigDecimal MAXIMO_POR_OPERACION = new BigDecimal("10000.00");

    public BigDecimal depositar(Long idCuenta, BigDecimal valor) {
        return operar(idCuenta, valor, "DEPOSITO", "Depósito bancario");
    }

    public BigDecimal retirar(Long idCuenta, BigDecimal valor) {
        return operar(idCuenta, valor, "RETIRO", "Retiro bancario");
    }

    private BigDecimal operar(Long idCuenta, BigDecimal valor, String tipo, String descripcion) {
        BigDecimal monto = validarValor(valor);
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            // Bloqueo pesimista: evita que dos operaciones concurrentes pisen el saldo
            Cuenta cuenta = em.find(Cuenta.class, idCuenta, LockModeType.PESSIMISTIC_WRITE);
            validarCuenta(cuenta);
            BigDecimal nuevoSaldo;
            if ("RETIRO".equals(tipo)) {
                if (cuenta.getSaldo().compareTo(monto) < 0) {
                    throw new IllegalArgumentException("Saldo insuficiente");
                }
                nuevoSaldo = cuenta.getSaldo().subtract(monto);
            } else {
                nuevoSaldo = cuenta.getSaldo().add(monto);
            }
            cuenta.setSaldo(nuevoSaldo);

            Movimiento movimiento = new Movimiento();
            movimiento.setCuenta(cuenta);
            movimiento.setTipo(tipo);
            movimiento.setValor(monto);
            movimiento.setDescripcion(descripcion);
            movimiento.setSaldoResultante(nuevoSaldo);
            em.persist(movimiento);

            em.getTransaction().commit();
            return nuevoSaldo;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    static BigDecimal validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El valor debe ser mayor que cero");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("El valor admite máximo dos decimales");
        }
        if (valor.compareTo(MAXIMO_POR_OPERACION) > 0) {
            throw new IllegalArgumentException("El valor supera el máximo por operación (USD 10.000,00)");
        }
        return valor.setScale(2, RoundingMode.UNNECESSARY);
    }

    static void validarCuenta(Cuenta cuenta) {
        if (cuenta == null) {
            throw new IllegalArgumentException("La cuenta no existe");
        }
        if (!cuenta.isActiva()) {
            throw new IllegalArgumentException("La cuenta no está activa");
        }
    }
}
