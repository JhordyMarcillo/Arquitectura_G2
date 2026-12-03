package com.eurekabank.controller;

import com.eurekabank.service.AccesoDenegadoException;
import com.eurekabank.service.PagoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** RF19: comprobante electronico, leido del pago guardado y solo para su duenio (QR16). */
@WebServlet("/pago/comprobante")
public class ComprobanteServlet extends Controlador {

    private final PagoService servicio = new PagoService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("pago", servicio.comprobante(texto(request, "referencia"), idCliente(request)));
            vista(request, response, "comprobante");
        } catch (AccesoDenegadoException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
