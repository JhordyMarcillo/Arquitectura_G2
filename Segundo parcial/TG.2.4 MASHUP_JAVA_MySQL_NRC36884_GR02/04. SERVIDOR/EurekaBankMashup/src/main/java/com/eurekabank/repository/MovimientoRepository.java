package com.eurekabank.repository;

import com.eurekabank.model.Movimiento;
import jakarta.persistence.EntityManager;
import java.util.List;

/** Acceso a la tabla movimientos. */
public class MovimientoRepository {

    private final EntityManager em;

    public MovimientoRepository(EntityManager em) {
        this.em = em;
    }

    public void guardar(Movimiento movimiento) {
        em.persist(movimiento);
    }

    /** Historial de una cuenta, del mas reciente al mas antiguo. */
    public List<Movimiento> listarPorCuenta(Long idCuenta) {
        return em.createQuery(
                        "SELECT m FROM Movimiento m WHERE m.cuenta.idCuenta = :id "
                                + "ORDER BY m.fecha DESC, m.idMovimiento DESC",
                        Movimiento.class)
                .setParameter("id", idCuenta)
                .getResultList();
    }
}
