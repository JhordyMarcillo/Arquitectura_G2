package com.eurekabank.controller;

import com.eurekabank.service.QRService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** RF12: devuelve la imagen PNG del código QR de un establecimiento (ZXing). */
@WebServlet("/qr/imagen")
public class QRServlet extends Controlador {

    private final QRService qrService = new QRService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Long id = aLong(req.getParameter("id"));
        if (id == null) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            byte[] png = qrService.imagen(id, 320);
            res.setContentType("image/png");
            res.setContentLength(png.length);
            res.getOutputStream().write(png);
        } catch (IllegalArgumentException e) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
