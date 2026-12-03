package com.eurekabank.controller;

import com.eurekabank.model.CodigoQR;
import com.eurekabank.model.Cuenta;
import com.eurekabank.repository.CuentaRepository;
import com.eurekabank.service.QRService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * RF14, RF15 y RF16: identifica el establecimiento a partir del QR leído y muestra
 * el formulario de importe y cuenta de origen, con la pantalla de confirmación.
 */
@WebServlet("/pago/qr")
public class IdentificarComercioServlet extends Controlador {

    private final QRService qrService = new QRService();
    private final CuentaRepository cuentas = new CuentaRepository();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!csrfValido(req)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            CodigoQR qr = qrService.identificar(req.getParameter("codigo"));
            List<Cuenta> propias = cuentas.listarPorCliente(clienteId(req)).stream()
                    .filter(Cuenta::isActiva).toList();
            req.setAttribute("qr", qr);
            req.setAttribute("comercio", qr.getEstablecimiento());
            req.setAttribute("cuentas", propias);
            // Clave única por intento de pago: si se reenvía el formulario no se cobra dos veces
            req.setAttribute("claveIdempotencia", UUID.randomUUID().toString());
            vista(req, res, "confirmar-pago.jsp");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            vista(req, res, "pago-qr.jsp");
        }
    }
}
