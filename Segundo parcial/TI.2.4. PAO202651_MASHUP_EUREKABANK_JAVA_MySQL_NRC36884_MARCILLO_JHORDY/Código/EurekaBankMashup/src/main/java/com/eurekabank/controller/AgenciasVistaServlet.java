package com.eurekabank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Parte 3: página con el mapa de agencias (Leaflet + OpenStreetMap + OSRM). */
@WebServlet("/agencias")
public class AgenciasVistaServlet extends Controlador {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        vista(req, res, "agencias.jsp");
    }
}
