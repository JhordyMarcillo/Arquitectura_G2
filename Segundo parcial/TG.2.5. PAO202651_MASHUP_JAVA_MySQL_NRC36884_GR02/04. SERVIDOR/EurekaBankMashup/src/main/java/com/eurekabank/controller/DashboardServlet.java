package com.eurekabank.controller;

import com.eurekabank.integration.ServicioExternoException;
import com.eurekabank.model.Conversion;
import com.eurekabank.model.Cuenta;
import com.eurekabank.service.ClienteService;
import com.eurekabank.service.ConversionService;
import com.eurekabank.service.CuentaService;
import com.eurekabank.service.NegocioException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel principal: el Mashup en una sola pantalla.
 * Datos del cliente y saldos (MySQL en AWS) + equivalente en otra moneda (Frankfurter).
 * Si la API no responde se muestran los saldos igual, con un aviso (INT03).
 */
@WebServlet("/dashboard")
public class DashboardServlet extends Controlador {

    /** Una fila del panel: la cuenta y su equivalente (o el motivo por el que no se pudo calcular). */
    public record Equivalencia(Cuenta cuenta, Conversion conversion, String aviso) {
    }

    static final List<String> MONEDAS = List.of("USD", "EUR", "GBP", "JPY", "CAD", "MXN", "COP", "BRL", "CHF");

    private final ClienteService clientes = new ClienteService();
    private final CuentaService cuentas = new CuentaService();
    private final ConversionService conversion = new ConversionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long idCliente = idCliente(request);
        String moneda = request.getParameter("moneda");
        if (moneda == null || !MONEDAS.contains(moneda)) {
            moneda = "EUR";
        }

        List<Equivalencia> filas = new ArrayList<>();
        for (Cuenta cuenta : cuentas.listarCuentas(idCliente)) {
            try {
                filas.add(new Equivalencia(cuenta,
                        conversion.convertir(cuenta.getSaldo(), cuenta.getMoneda(), moneda), null));
            } catch (ServicioExternoException | NegocioException e) {
                filas.add(new Equivalencia(cuenta, null, "No fue posible obtener la tasa: " + e.getMessage()));
            }
        }
        request.setAttribute("cliente", clientes.obtener(idCliente));
        request.setAttribute("filas", filas);
        request.setAttribute("moneda", moneda);
        request.setAttribute("monedas", MONEDAS);
        vista(request, response, "dashboard");
    }
}
