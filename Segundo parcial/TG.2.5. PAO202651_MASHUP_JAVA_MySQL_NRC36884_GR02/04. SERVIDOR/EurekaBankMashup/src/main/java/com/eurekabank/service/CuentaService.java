package com.eurekabank.service;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Cuenta;
import com.eurekabank.model.Movimiento;
import com.eurekabank.repository.CuentaRepository;
import com.eurekabank.repository.MovimientoRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;

/**
 * Reglas de negocio de las cuentas: consultas, depositos y retiros.
 *  - No se aceptan valores negativos ni cero.
 *  - No se puede retirar mas que el saldo.
 *  - No se operan cuentas inactivas ni cuentas de otro cliente.
 *  - Cada operacion deja su movimiento en el historial.
 */
public class CuentaService {

    public List<Cuenta> listarCuentas(Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return new CuentaRepository(em).listarPorCliente(idCliente);
        } finally {
            em.close();
        }
    }

    public List<Cuenta> listarCuentasActivas(Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return new CuentaRepository(em).listarActivasPorCliente(idCliente);
        } finally {
            em.close();
        }
    }

    /** Cuenta del cliente; si no existe o es de otro cliente se rechaza. */
    public Cuenta obtenerCuentaDelCliente(Long idCuenta, Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            CuentaRepository cuentas = new CuentaRepository(em);
            Cuenta cuenta = cuentas.buscarPorId(idCuenta);
            if (cuenta == null) {
                throw new NegocioException("La cuenta no existe");
            }
            if (!cuentas.perteneceAlCliente(idCuenta, idCliente)) {
                throw new AccesoDenegadoException("La cuenta no pertenece al cliente");
            }
            return cuenta;
        } finally {
            em.close();
        }
    }

    public List<Movimiento> listarMovimientos(Long idCuenta, Long idCliente) {
        obtenerCuentaDelCliente(idCuenta, idCliente);
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return new MovimientoRepository(em).listarPorCuenta(idCuenta);
        } finally {
            em.close();
        }
    }

    public Movimiento depositar(Long idCuenta, Long idCliente, BigDecimal valor) {
        return registrar(idCuenta, idCliente, valor, Movimiento.DEPOSITO);
    }

    public Movimiento retirar(Long idCuenta, Long idCliente, BigDecimal valor) {
        return registrar(idCuenta, idCliente, valor, Movimiento.RETIRO);
    }

    private Movimiento registrar(Long idCuenta, Long idCliente, BigDecimal valor, String tipo) {
        validarValor(valor);
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            CuentaRepository cuentas = new CuentaRepository(em);

            // Bloqueo de escritura: dos operaciones simultaneas no leen el mismo saldo
            Cuenta cuenta = cuentas.buscarParaActualizar(idCuenta);
            if (cuenta == null) {
                throw new NegocioException("La cuenta no existe");
            }
            if (!cuentas.perteneceAlCliente(idCuenta, idCliente)) {
                throw new AccesoDenegadoException("La cuenta no pertenece al cliente");
            }
            if (!cuenta.estaActiva()) {
                throw new NegocioException("La cuenta no está activa");
            }

            BigDecimal nuevoSaldo;
            String descripcion;
            if (Movimiento.DEPOSITO.equals(tipo)) {
                nuevoSaldo = cuenta.getSaldo().add(valor);
                descripcion = "Depósito bancario";
            } else {
                if (!cuenta.tieneSaldoPara(valor)) {
                    throw new NegocioException("Saldo insuficiente");
                }
                nuevoSaldo = cuenta.getSaldo().subtract(valor);
                descripcion = "Retiro bancario";
            }
            cuenta.setSaldo(nuevoSaldo);

            Movimiento movimiento = Movimiento.de(cuenta, tipo, valor, descripcion, nuevoSaldo);
            new MovimientoRepository(em).guardar(movimiento);

            em.getTransaction().commit();
            return movimiento;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    static void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("El valor debe ser mayor que cero");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new NegocioException("El valor admite máximo dos decimales");
        }
    }
}
