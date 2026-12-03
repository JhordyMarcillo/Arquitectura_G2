package com.eurekabank.service;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Agencia;
import com.eurekabank.repository.AgenciaRepository;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Reglas para mostrar agencias en el mapa:
 *  - solo agencias activas (lo filtra la consulta);
 *  - con latitud y longitud dentro de rangos validos (las demas se excluyen y se registran).
 */
public class AgenciaService {

    private static final Logger LOG = Logger.getLogger(AgenciaService.class.getName());

    public List<Agencia> listarDisponibles() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return filtrarValidas(new AgenciaRepository(em).listarActivas());
        } finally {
            em.close();
        }
    }

    static List<Agencia> filtrarValidas(List<Agencia> agencias) {
        List<Agencia> validas = new ArrayList<>();
        for (Agencia agencia : agencias) {
            if (agencia.tieneCoordenadasValidas()) {
                validas.add(agencia);
            } else {
                LOG.warning(() -> "Agencia " + agencia.getCodigo()
                        + " excluida del mapa: coordenadas fuera de rango");
            }
        }
        return validas;
    }
}
