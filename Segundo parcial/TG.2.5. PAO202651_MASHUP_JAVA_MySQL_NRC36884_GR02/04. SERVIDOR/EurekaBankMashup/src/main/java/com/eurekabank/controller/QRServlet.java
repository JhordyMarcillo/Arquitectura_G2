package com.eurekabank.controller;

import com.eurekabank.service.QRService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Devuelve la imagen PNG del QR de un comercio. Solo el administrador (lo controla SeguridadFiltro). */
@WebServlet("/qr/imagen")
public class QRServlet extends Controlador {

    private final QRService servicio = new QRService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long idQR = entero(request, "id");
        if (idQR == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        byte[] imagen = servicio.imagen(idQR);
        if (imagen == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-store");
        if ("1".equals(request.getParameter("descargar"))) {
            response.setHeader("Content-Disposition", "attachment; filename=\"qr-eurekabank-" + idQR + ".png\"");
        }
        response.getOutputStream().write(imagen);
    }
}
