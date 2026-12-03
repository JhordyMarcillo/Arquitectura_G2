package com.eurekabank.controller;

import com.eurekabank.integration.FrankfurterClient;
import com.eurekabank.model.Conversion;
import com.eurekabank.model.Cuenta;
import com.eurekabank.repository.CuentaRepository;
import com.eurekabank.service.ConversionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

/** RF08 y RF09: conversión de importes y saldos con la API externa Frankfurter. */
@WebServlet("/conversion")
public class ConversionServlet extends Controlador {

    private final ConversionService servicio = new ConversionService();
    private final CuentaRepository cuentas = new CuentaRepository();

    /** Corrección del taller: el enlace del panel necesita el formulario (GET). */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        prepararFormulario(req);
        vista(req, res, "conversion.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        prepararFormulario(req);
        String origen = req.getParameter("origen");
        String destino = req.getParameter("destino");
        req.setAttribute("origenSel", origen);
        req.setAttribute("destinoSel", destino);
        try {
            BigDecimal importe;
            Long idCuenta = aLong(req.getParameter("idCuenta"));
            if (idCuenta != null) {
                // RF09: convertir el saldo de una cuenta propia
                if (!cuentas.perteneceAlCliente(idCuenta, clienteId(req))) {
                    res.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                Cuenta c = cuentas.buscarPorId(idCuenta);
                importe = c.getSaldo();
                origen = c.getMoneda();
                req.setAttribute("cuentaConvertida", c);
            } else {
                importe = new BigDecimal(req.getParameter("importe").trim());
            }
            Conversion conversion = servicio.convertir(importe, origen, destino);
            req.setAttribute("conversion", conversion);
        } catch (FrankfurterClient.ServicioExternoException e) {
            getServletContext().log("Frankfurter no respondió", e);
            req.setAttribute("error", "El servicio externo de tipos de cambio no está disponible. Intente más tarde.");
        } catch (IllegalArgumentException | NullPointerException e) {
            req.setAttribute("error", e instanceof NumberFormatException || e.getMessage() == null
                    ? "Ingrese un importe válido." : e.getMessage());
        }
        vista(req, res, "conversion.jsp");
    }

    private void prepararFormulario(HttpServletRequest req) {
        req.setAttribute("monedas", ConversionService.MONEDAS);
        req.setAttribute("cuentas", cuentas.listarPorCliente(clienteId(req)));
    }
}
