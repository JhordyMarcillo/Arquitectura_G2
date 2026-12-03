package com.eurekabank.repository;

import com.eurekabank.model.Cuenta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;

/**
 * Acceso a la tabla cuentas. Recibe el EntityManager de la unidad de trabajo,
 * asi varias consultas pueden participar en la misma transaccion.
 */
public class CuentaRepository {

    private final EntityManager em;

    public CuentaRepository(EntityManager em) {
        this.em = em;
    }

    public Cuenta buscarPorId(Long idCuenta) {
        return em.find(Cuenta.class, idCuenta);
    }

    /** Bloquea la fila (SELECT ... FOR UPDATE) mientras dura la transaccion. */
    public Cuenta buscarParaActualizar(Long idCuenta) {
        return em.find(Cuenta.class, idCuenta, LockModeType.PESSIMISTIC_WRITE);
    }

    public Cuenta buscarPorNumero(String numeroCuenta) {
        return em.createQuery(
                        "SELECT c FROM Cuenta c JOIN FETCH c.cliente WHERE c.numeroCuenta = :numero",
                        Cuenta.class)
                .setParameter("numero", numeroCuenta)
                .getResultStream().findFirst().orElse(null);
    }

    public List<Cuenta> listarPorCliente(Long idCliente) {
        return em.createQuery(
                        "SELECT c FROM Cuenta c WHERE c.cliente.idCliente = :id ORDER BY c.numeroCuenta",
                        Cuenta.class)
                .setParameter("id", idCliente)
                .getResultList();
    }

    public List<Cuenta> listarActivasPorCliente(Long idCliente) {
        return em.createQuery(
                        "SELECT c FROM Cuenta c WHERE c.cliente.idCliente = :id AND c.estado = :estado "
                                + "ORDER BY c.numeroCuenta",
                        Cuenta.class)
                .setParameter("id", idCliente)
                .setParameter("estado", Cuenta.ACTIVA)
                .getResultList();
    }

    public boolean perteneceAlCliente(Long idCuenta, Long idCliente) {
        Long cantidad = em.createQuery(
                        "SELECT COUNT(c) FROM Cuenta c WHERE c.idCuenta = :cuenta AND c.cliente.idCliente = :cliente",
                        Long.class)
                .setParameter("cuenta", idCuenta)
                .setParameter("cliente", idCliente)
                .getSingleResult();
        return cantidad > 0;
    }
}
