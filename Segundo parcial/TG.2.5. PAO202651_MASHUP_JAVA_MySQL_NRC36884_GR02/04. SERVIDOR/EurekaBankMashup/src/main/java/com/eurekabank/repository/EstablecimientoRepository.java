package com.eurekabank.repository;

import com.eurekabank.model.CodigoQR;
import com.eurekabank.model.Establecimiento;
import jakarta.persistence.EntityManager;
import java.util.List;

/** Acceso a las tablas establecimientos y codigos_qr. */
public class EstablecimientoRepository {

    private final EntityManager em;

    public EstablecimientoRepository(EntityManager em) {
        this.em = em;
    }

    public void guardar(Establecimiento establecimiento) {
        em.persist(establecimiento);
    }

    public void guardar(CodigoQR codigo) {
        em.persist(codigo);
    }

    public Establecimiento buscarPorId(Long idEstablecimiento) {
        return em.find(Establecimiento.class, idEstablecimiento);
    }

    public boolean existeRuc(String ruc) {
        return em.createQuery("SELECT COUNT(e) FROM Establecimiento e WHERE e.ruc = :ruc", Long.class)
                .setParameter("ruc", ruc).getSingleResult() > 0;
    }

    public boolean cuentaYaRecibePagos(Long idCuenta) {
        return em.createQuery(
                        "SELECT COUNT(e) FROM Establecimiento e WHERE e.cuentaReceptora.idCuenta = :id", Long.class)
                .setParameter("id", idCuenta).getSingleResult() > 0;
    }

    public List<Establecimiento> listarTodos() {
        return em.createQuery(
                        "SELECT e FROM Establecimiento e JOIN FETCH e.cuentaReceptora ORDER BY e.nombre",
                        Establecimiento.class)
                .getResultList();
    }

    public List<CodigoQR> listarCodigos() {
        return em.createQuery(
                        "SELECT q FROM CodigoQR q JOIN FETCH q.establecimiento ORDER BY q.idQR DESC",
                        CodigoQR.class)
                .getResultList();
    }

    public CodigoQR buscarCodigo(Long idQR) {
        return em.find(CodigoQR.class, idQR);
    }

    /** QR con su comercio y la cuenta receptora (las tres cosas que necesita un pago). */
    public CodigoQR buscarCodigoPorToken(String token) {
        return em.createQuery(
                        "SELECT q FROM CodigoQR q JOIN FETCH q.establecimiento e "
                                + "JOIN FETCH e.cuentaReceptora WHERE q.token = :token",
                        CodigoQR.class)
                .setParameter("token", token)
                .getResultStream().findFirst().orElse(null);
    }
}
