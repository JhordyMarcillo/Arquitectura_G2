package com.eurekabank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Localizador de agencias (mapa Leaflet + rutas OSRM). Es publico: no requiere iniciar sesion. */
@WebServlet("/agencias")
public class AgenciasVistaServlet extends Controlador {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        vista(request, response, "agencias");
    }
}
