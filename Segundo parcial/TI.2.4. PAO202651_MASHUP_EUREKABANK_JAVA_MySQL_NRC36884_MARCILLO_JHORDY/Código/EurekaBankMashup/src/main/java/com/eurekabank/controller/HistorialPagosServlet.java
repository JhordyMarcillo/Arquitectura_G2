package com.eurekabank.controller;

import com.eurekabank.repository.PagoRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** RF20: historial de pagos QR del cliente autenticado. */
@WebServlet("/pagos/historial")
public class HistorialPagosServlet extends Controlador {

    private final PagoRepository pagos = new PagoRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("pagos", pagos.historialDelCliente(clienteId(req)));
        vista(req, res, "historial-pagos.jsp");
    }
}
