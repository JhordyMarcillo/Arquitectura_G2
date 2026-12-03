package com.eurekabank.controller;

import com.eurekabank.service.PagoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** RF20: pagos QR realizados por el cliente autenticado. */
@WebServlet("/pago/historial")
public class HistorialPagosServlet extends Controlador {

    private final PagoService servicio = new PagoService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("pagos", servicio.historial(idCliente(request)));
        vista(request, response, "historial-pagos");
    }
}
