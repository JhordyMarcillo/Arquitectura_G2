package com.eurekabank.service;

import com.eurekabank.model.Agencia;
import com.eurekabank.repository.AgenciaRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reglas de negocio de las agencias:
 * solo activas, con coordenadas presentes y dentro de rangos geográficos válidos.
 */
public class AgenciaService {

    private static final BigDecimal LAT_MAX = new BigDecimal("90");
    private static final BigDecimal LON_MAX = new BigDecimal("180");

    private final AgenciaRepository repo = new AgenciaRepository();

    public List<Map<String, Object>> listarDisponibles() {
        return repo.listarActivas().stream()
                .filter(AgenciaService::coordenadasValidas)
                .map(AgenciaService::aMapa)
                .toList();
    }

    static boolean coordenadasValidas(Agencia a) {
        return a.getLatitud() != null && a.getLongitud() != null
                && a.getLatitud().abs().compareTo(LAT_MAX) <= 0
                && a.getLongitud().abs().compareTo(LON_MAX) <= 0;
    }

    /** Solo se publican los datos que necesita el mapa. */
    private static Map<String, Object> aMapa(Agencia a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getIdAgencia());
        m.put("codigo", a.getCodigo());
        m.put("nombre", a.getNombre());
        m.put("direccion", a.getDireccion());
        m.put("ciudad", a.getCiudad());
        m.put("provincia", a.getProvincia());
        m.put("telefono", a.getTelefono());
        m.put("correo", a.getCorreo());
        m.put("latitud", a.getLatitud());
        m.put("longitud", a.getLongitud());
        m.put("horario", a.getHorario());
        m.put("servicios", a.getServicios());
        return m;
    }
}
