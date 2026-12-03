package com.eurekabank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** RF13: pantalla para escanear el QR con la cámara (html5-qrcode) o escribir el código. */
@WebServlet("/pago-qr")
public class PagoQRServlet extends Controlador {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        vista(req, res, "pago-qr.jsp");
    }
}
