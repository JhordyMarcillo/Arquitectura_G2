package com.eurekabank.repository;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.CodigoQR;
import jakarta.persistence.EntityManager;
import java.util.List;

public class EstablecimientoRepository {

    /** Códigos QR activos con su establecimiento, para la página de establecimientos. */
    public List<CodigoQR> listarQrActivos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT q FROM CodigoQR q JOIN FETCH q.establecimiento e "
                            + "WHERE q.estado = 'ACTIVO' AND e.estado = 'ACTIVO' ORDER BY e.nombre",
                    CodigoQR.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
