package com.eurekabank.service;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Cliente;
import com.eurekabank.repository.ClienteRepository;
import jakarta.persistence.EntityManager;

/** Consulta de los datos del cliente autenticado (RF02). */
public class ClienteService {

    public Cliente obtener(Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Cliente cliente = new ClienteRepository(em).buscarPorId(idCliente);
            if (cliente == null) {
                throw new NegocioException("El cliente no existe");
            }
            return cliente;
        } finally {
            em.close();
        }
    }
}
