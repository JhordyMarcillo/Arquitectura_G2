package com.eurekabank.controller;

import com.eurekabank.model.Pago;
import com.eurekabank.repository.PagoRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

/** RF19: comprobante electrónico del pago (solo el dueño del pago puede verlo). */
@WebServlet("/pago/comprobante")
public class ComprobanteServlet extends Controlador {

    private final PagoRepository pagos = new PagoRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String ref = req.getParameter("ref");
        Optional<Pago> pago = ref == null ? Optional.empty() : pagos.buscarDelCliente(ref, clienteId(req));
        if (pago.isEmpty()) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("pago", pago.get());
        vista(req, res, "comprobante.jsp");
    }
}
