package com.eurekabank.controller;

import com.eurekabank.integration.ServicioExternoException;
import com.eurekabank.service.ConversionService;
import com.eurekabank.service.NegocioException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

/** RF08 y RF09: conversor de monedas con la API REST externa Frankfurter. */
@WebServlet("/conversion")
public class ConversionServlet extends Controlador {

    private final ConversionService servicio = new ConversionService();

    /** Muestra el formulario (opcionalmente con el saldo de una cuenta ya cargado). */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("monedas", DashboardServlet.MONEDAS);
        request.setAttribute("importe", request.getParameter("importe"));
        request.setAttribute("origen", request.getParameter("origen"));
        request.setAttribute("destino", request.getParameter("destino"));
        vista(request, response, "conversion");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        BigDecimal importe = importe(request, "importe");
        String origen = texto(request, "origen").toUpperCase();
        String destino = texto(request, "destino").toUpperCase();
        request.setAttribute("monedas", DashboardServlet.MONEDAS);
        request.setAttribute("importe", request.getParameter("importe"));
        request.setAttribute("origen", origen);
        request.setAttribute("destino", destino);
        try {
            if (importe == null) {
                throw new NegocioException("Importe inválido");
            }
            request.setAttribute("conversion", servicio.convertir(importe, origen, destino));
        } catch (NegocioException e) {
            request.setAttribute("error", e.getMessage());
        } catch (ServicioExternoException e) {
            // API04 / API05: error controlado, la aplicacion sigue funcionando
            request.setAttribute("error", e.getMessage());
        }
        vista(request, response, "conversion");
    }
}
