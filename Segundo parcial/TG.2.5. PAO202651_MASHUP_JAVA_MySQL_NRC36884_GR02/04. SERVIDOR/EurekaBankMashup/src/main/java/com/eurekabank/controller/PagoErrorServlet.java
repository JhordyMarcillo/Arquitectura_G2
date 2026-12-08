package com.eurekabank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Muestra por que se rechazo un QR o un pago (mensaje controlado, sin detalles internos). */
@WebServlet("/pago/error")
public class PagoErrorServlet extends Controlador {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        vista(request, response, "pago-error");
    }
}
