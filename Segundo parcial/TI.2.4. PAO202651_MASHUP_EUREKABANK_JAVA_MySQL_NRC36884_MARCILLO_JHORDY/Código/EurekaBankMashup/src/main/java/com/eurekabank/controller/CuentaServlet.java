package com.eurekabank.controller;

import com.eurekabank.repository.CuentaRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** RF03 y RF04: cuentas del cliente autenticado con su saldo. */
@WebServlet("/cuentas")
public class CuentaServlet extends Controlador {

    private final CuentaRepository cuentas = new CuentaRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("cuentas", cuentas.listarPorCliente(clienteId(req)));
        vista(req, res, "cuentas.jsp");
    }
}
