package com.eurekabank.controller;

import com.eurekabank.service.CuentaService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** RF03 y RF04: cuentas del cliente autenticado con su saldo. */
@WebServlet("/cuentas")
public class CuentaServlet extends Controlador {

    private final CuentaService servicio = new CuentaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Solo las cuentas del cliente de la sesion
        request.setAttribute("cuentas", servicio.listarCuentas(idCliente(request)));
        vista(request, response, "cuentas");
    }
}
