package com.eurekabank.controller;

import com.eurekabank.service.AgenciaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/** Servicio REST interno: GET /api/agencias devuelve en JSON las agencias activas de MySQL. */
@WebServlet("/api/agencias")
public class AgenciaServlet extends Controlador {

    private final AgenciaService servicio = new AgenciaService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        try {
            mapper.writeValue(res.getOutputStream(), servicio.listarDisponibles());
        } catch (RuntimeException e) {
            getServletContext().log("No se pudieron consultar las agencias", e);
            res.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            mapper.writeValue(res.getOutputStream(), Map.of("error", "No se pudieron consultar las agencias"));
        }
    }
}
