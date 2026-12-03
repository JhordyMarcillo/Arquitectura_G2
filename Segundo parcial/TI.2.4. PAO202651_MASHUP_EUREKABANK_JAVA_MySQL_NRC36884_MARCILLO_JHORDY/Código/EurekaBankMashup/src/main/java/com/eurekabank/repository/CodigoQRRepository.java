package com.eurekabank.repository;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.CodigoQR;
import jakarta.persistence.EntityManager;
import java.util.Optional;

public class CodigoQRRepository {

    /** Busca un QR por su token, con el establecimiento y su cuenta receptora. */
    public Optional<CodigoQR> buscarPorToken(String token) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT q FROM CodigoQR q JOIN FETCH q.establecimiento e JOIN FETCH e.cuentaReceptora "
                            + "WHERE q.token = :t", CodigoQR.class)
                    .setParameter("t", token)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }

    public Optional<CodigoQR> buscarPorId(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT q FROM CodigoQR q JOIN FETCH q.establecimiento WHERE q.idQr = :id", CodigoQR.class)
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }
}
