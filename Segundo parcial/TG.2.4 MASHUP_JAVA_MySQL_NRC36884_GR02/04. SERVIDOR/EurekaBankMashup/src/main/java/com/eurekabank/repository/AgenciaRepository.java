package com.eurekabank.repository;

import com.eurekabank.model.Agencia;
import jakarta.persistence.EntityManager;
import java.util.List;

/** Acceso a la tabla agencias. La consulta es JPQL: Hibernate la traduce a SQL de MySQL. */
public class AgenciaRepository {

    private final EntityManager em;

    public AgenciaRepository(EntityManager em) {
        this.em = em;
    }

    public List<Agencia> listarActivas() {
        return em.createQuery(
                        "SELECT a FROM Agencia a WHERE a.estado = :estado ORDER BY a.nombre", Agencia.class)
                .setParameter("estado", Agencia.ACTIVA)
                .getResultList();
    }
}
