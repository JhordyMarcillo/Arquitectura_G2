package com.eurekabank.controller;

import com.eurekabank.model.Agencia;
import com.eurekabank.service.AgenciaService;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servicio REST GET /api/agencias: agencias activas con coordenadas validas, en JSON.
 * Se envia un DTO para no exponer la entidad JPA ni datos internos.
 */
@WebServlet("/api/agencias")
public class AgenciaServlet extends Controlador {

    private static final Logger LOG = Logger.getLogger(AgenciaServlet.class.getName());
    private final AgenciaService servicio = new AgenciaService();
    private final Gson gson = new Gson();

    /** Campos que recibe el navegador (DTO). */
    record AgenciaDTO(Long idAgencia, String codigo, String nombre, String direccion, String ciudad,
                      String provincia, String telefono, String correo, double latitud, double longitud,
                      String horario, String servicios) {

        static AgenciaDTO de(Agencia a) {
            return new AgenciaDTO(a.getIdAgencia(), a.getCodigo(), a.getNombre(), a.getDireccion(),
                    a.getCiudad(), a.getProvincia(), a.getTelefono(), a.getCorreo(),
                    a.getLatitud().doubleValue(), a.getLongitud().doubleValue(), a.getHorario(), a.getServicios());
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            List<AgenciaDTO> agencias = servicio.listarDisponibles().stream().map(AgenciaDTO::de).toList();
            response.getWriter().write(gson.toJson(agencias));
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error al consultar agencias", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"No fue posible consultar las agencias\"}");
        }
    }
}
