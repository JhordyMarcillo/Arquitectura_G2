package com.eurekabank.repository;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Usuario;
import jakarta.persistence.EntityManager;
import java.util.Optional;

public class UsuarioRepository {

    /** Busca el usuario activo con su cliente (JOIN FETCH para usarlo fuera del EntityManager). */
    public Optional<Usuario> buscarPorUsername(String username) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT u FROM Usuario u JOIN FETCH u.cliente WHERE u.username = :u", Usuario.class)
                    .setParameter("u", username)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }
}
