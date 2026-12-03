package com.eurekabank.controller;

import com.eurekabank.integration.FrankfurterClient;
import com.eurekabank.model.Cuenta;
import com.eurekabank.model.TasaCambio;
import com.eurekabank.repository.ClienteRepository;
import com.eurekabank.repository.CuentaRepository;
import com.eurekabank.repository.MovimientoRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** RF02 y RF04: panel con los datos del cliente, sus saldos y la tasa del día (mashup). */
@WebServlet("/dashboard")
public class DashboardServlet extends Controlador {

    private final ClienteRepository clientes = new ClienteRepository();
    private final CuentaRepository cuentas = new CuentaRepository();
    private final MovimientoRepository movimientos = new MovimientoRepository();
    private final FrankfurterClient frankfurter = new FrankfurterClient();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Long id = clienteId(req);
        List<Cuenta> lista = cuentas.listarPorCliente(id);
        BigDecimal total = lista.stream().filter(c -> "USD".equals(c.getMoneda()))
                .map(Cuenta::getSaldo).reduce(BigDecimal.ZERO, BigDecimal::add);

        req.setAttribute("cliente", clientes.buscarPorId(id));
        req.setAttribute("cuentas", lista);
        req.setAttribute("totalUsd", total);
        req.setAttribute("ultimos", movimientos.ultimosDelCliente(id, 5));

        // Información externa: si Frankfurter falla, el panel sigue funcionando sin ella
        try {
            TasaCambio tasa = frankfurter.obtenerTasa("USD", "EUR");
            req.setAttribute("tasaEur", tasa);
            req.setAttribute("totalEur", total.multiply(tasa.tasa()).setScale(2, RoundingMode.HALF_UP));
        } catch (RuntimeException e) {
            req.setAttribute("tasaError", "Servicio de tipos de cambio no disponible en este momento.");
        }
        vista(req, res, "dashboard.jsp");
    }
}
