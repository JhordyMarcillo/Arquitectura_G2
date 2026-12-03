package com.eurekabank.controller;

import com.eurekabank.repository.EstablecimientoRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** RF11 y RF12: comercios afiliados con su código QR (para imprimirlo o escanearlo en la demo). */
@WebServlet("/establecimientos")
public class EstablecimientosServlet extends Controlador {

    private final EstablecimientoRepository repo = new EstablecimientoRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("codigos", repo.listarQrActivos());
        vista(req, res, "establecimientos.jsp");
    }
}
