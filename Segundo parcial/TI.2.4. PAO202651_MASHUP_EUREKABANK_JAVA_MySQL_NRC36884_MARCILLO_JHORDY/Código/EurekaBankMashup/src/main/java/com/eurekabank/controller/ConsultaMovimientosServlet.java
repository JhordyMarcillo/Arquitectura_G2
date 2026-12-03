package com.eurekabank.controller;

import com.eurekabank.repository.CuentaRepository;
import com.eurekabank.repository.MovimientoRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** RF05 y RF10: historial de movimientos de una cuenta del cliente. */
@WebServlet("/movimientos/lista")
public class ConsultaMovimientosServlet extends Controlador {

    private final CuentaRepository cuentas = new CuentaRepository();
    private final MovimientoRepository movimientos = new MovimientoRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Long idCuenta = aLong(req.getParameter("idCuenta"));
        // Se verifica antes que la cuenta pertenezca al cliente autenticado
        if (idCuenta == null || !cuentas.perteneceAlCliente(idCuenta, clienteId(req))) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        req.setAttribute("cuenta", cuentas.buscarPorId(idCuenta));
        req.setAttribute("movimientos", movimientos.listarPorCuenta(idCuenta));
        vista(req, res, "movimientos.jsp");
    }
}
