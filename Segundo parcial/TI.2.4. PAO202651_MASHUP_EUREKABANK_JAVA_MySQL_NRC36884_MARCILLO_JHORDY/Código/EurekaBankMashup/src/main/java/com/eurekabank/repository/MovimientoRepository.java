package com.eurekabank.repository;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Movimiento;
import jakarta.persistence.EntityManager;
import java.util.List;

public class MovimientoRepository {

    public List<Movimiento> listarPorCuenta(Long idCuenta) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT m FROM Movimiento m WHERE m.cuenta.idCuenta = :id ORDER BY m.fecha DESC, m.idMovimiento DESC",
                    Movimiento.class)
                    .setParameter("id", idCuenta)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Últimos movimientos de todas las cuentas del cliente (para el panel). */
    public List<Movimiento> ultimosDelCliente(Long idCliente, int limite) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT m FROM Movimiento m JOIN FETCH m.cuenta c "
                            + "WHERE c.cliente.idCliente = :id ORDER BY m.fecha DESC, m.idMovimiento DESC",
                    Movimiento.class)
                    .setParameter("id", idCliente)
                    .setMaxResults(limite)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
