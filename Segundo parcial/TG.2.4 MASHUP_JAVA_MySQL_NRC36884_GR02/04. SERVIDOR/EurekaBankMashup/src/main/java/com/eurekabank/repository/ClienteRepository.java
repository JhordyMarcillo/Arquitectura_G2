package com.eurekabank.repository;

import com.eurekabank.model.Cliente;
import com.eurekabank.model.Usuario;
import jakarta.persistence.EntityManager;

/** Acceso a las tablas clientes y usuarios. */
public class ClienteRepository {

    private final EntityManager em;

    public ClienteRepository(EntityManager em) {
        this.em = em;
    }

    public Cliente buscarPorId(Long idCliente) {
        return em.find(Cliente.class, idCliente);
    }

    /** Usuario con su cliente ya cargado (se usa al iniciar sesion). */
    public Usuario buscarUsuario(String username) {
        return em.createQuery(
                        "SELECT u FROM Usuario u JOIN FETCH u.cliente WHERE u.username = :username",
                        Usuario.class)
                .setParameter("username", username)
                .getResultStream().findFirst().orElse(null);
    }
}
