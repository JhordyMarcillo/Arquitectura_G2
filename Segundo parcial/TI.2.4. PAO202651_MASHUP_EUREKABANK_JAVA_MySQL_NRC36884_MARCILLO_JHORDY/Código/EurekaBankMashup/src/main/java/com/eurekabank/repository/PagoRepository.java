package com.eurekabank.repository;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Pago;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class PagoRepository {

    private static final String CON_DATOS =
            "SELECT p FROM Pago p JOIN FETCH p.establecimiento JOIN FETCH p.cuentaOrigen JOIN FETCH p.cliente ";

    public List<Pago> historialDelCliente(Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(CON_DATOS + "WHERE p.cliente.idCliente = :id ORDER BY p.fechaPago DESC, p.idPago DESC",
                            Pago.class)
                    .setParameter("id", idCliente)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Comprobante: solo si el pago pertenece al cliente autenticado. */
    public Optional<Pago> buscarDelCliente(String referencia, Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(CON_DATOS + "WHERE p.referencia = :r AND p.cliente.idCliente = :c", Pago.class)
                    .setParameter("r", referencia)
                    .setParameter("c", idCliente)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }
}
