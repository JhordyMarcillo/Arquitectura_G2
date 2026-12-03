package com.eurekabank.repository;

import com.eurekabank.model.Pago;
import jakarta.persistence.EntityManager;
import java.util.List;

/** Acceso a la tabla pagos. */
public class PagoRepository {

    private final EntityManager em;

    public PagoRepository(EntityManager em) {
        this.em = em;
    }

    public void guardar(Pago pago) {
        em.persist(pago);
    }

    public Pago buscarPorClave(String claveIdempotencia) {
        return em.createQuery("SELECT p FROM Pago p WHERE p.claveIdempotencia = :clave", Pago.class)
                .setParameter("clave", claveIdempotencia)
                .getResultStream().findFirst().orElse(null);
    }

    /** El comprobante solo se entrega si el pago pertenece al cliente autenticado. */
    public Pago buscarComprobante(String referencia, Long idCliente) {
        return em.createQuery(
                        "SELECT p FROM Pago p JOIN FETCH p.cliente JOIN FETCH p.establecimiento "
                                + "JOIN FETCH p.cuentaOrigen "
                                + "WHERE p.referencia = :referencia AND p.cliente.idCliente = :cliente",
                        Pago.class)
                .setParameter("referencia", referencia)
                .setParameter("cliente", idCliente)
                .getResultStream().findFirst().orElse(null);
    }

    public List<Pago> listarPorCliente(Long idCliente) {
        return em.createQuery(
                        "SELECT p FROM Pago p JOIN FETCH p.establecimiento JOIN FETCH p.cuentaOrigen "
                                + "WHERE p.cliente.idCliente = :id ORDER BY p.fechaPago DESC",
                        Pago.class)
                .setParameter("id", idCliente)
                .getResultList();
    }
}
