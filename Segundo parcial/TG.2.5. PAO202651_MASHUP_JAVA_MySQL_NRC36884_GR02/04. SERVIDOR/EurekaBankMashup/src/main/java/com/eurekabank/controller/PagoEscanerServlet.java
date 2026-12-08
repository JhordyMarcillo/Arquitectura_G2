package com.eurekabank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Pantalla para escanear el QR del comercio con la camara (o escribir el token). */
@WebServlet("/pago/escanear")
public class PagoEscanerServlet extends Controlador {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        vista(request, response, "pago-qr");
    }
}
