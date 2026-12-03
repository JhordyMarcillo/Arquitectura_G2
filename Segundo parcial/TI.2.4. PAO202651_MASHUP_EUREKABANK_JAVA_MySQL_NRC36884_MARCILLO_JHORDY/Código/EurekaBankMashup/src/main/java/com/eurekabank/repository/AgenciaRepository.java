package com.eurekabank.repository;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Agencia;
import jakarta.persistence.EntityManager;
import java.util.List;

public class AgenciaRepository {

    /** JPQL: Hibernate lo traduce al SQL de MySQL. */
    public List<Agencia> listarActivas() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT a FROM Agencia a WHERE a.estado = 'ACTIVA' ORDER BY a.nombre", Agencia.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
