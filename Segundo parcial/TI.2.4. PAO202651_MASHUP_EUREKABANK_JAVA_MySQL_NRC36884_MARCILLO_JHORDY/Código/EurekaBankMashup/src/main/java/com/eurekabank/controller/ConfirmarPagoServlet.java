package com.eurekabank.controller;

import com.eurekabank.service.PagoService;
import com.eurekabank.service.QRService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** RF17 y RF18: recibe la autorización del cliente y procesa el pago de forma atómica. */
@WebServlet("/pago/confirmar")
public class ConfirmarPagoServlet extends Controlador {

    private final PagoService pagos = new PagoService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!csrfValido(req)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            String token = QRService.extraerToken(req.getParameter("token"));
            Long idCuenta = Long.valueOf(req.getParameter("idCuenta"));
            BigDecimal importe = new BigDecimal(req.getParameter("importe").trim());
            String referencia = pagos.pagar(clienteId(req), token, idCuenta, importe,
                    req.getParameter("claveIdempotencia"));
            redirigir(req, res, "/pago/comprobante?ref=" + URLEncoder.encode(referencia, StandardCharsets.UTF_8));
        } catch (SecurityException e) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (IllegalArgumentException | NullPointerException e) {
            mensaje(req, "error", "Pago rechazado: " + (e instanceof NumberFormatException || e.getMessage() == null
                    ? "datos inválidos." : e.getMessage()));
            redirigir(req, res, "/pago-qr");
        } catch (RuntimeException e) {
            getServletContext().log("Error al procesar el pago QR", e);
            mensaje(req, "error", "No se pudo procesar el pago. No se realizó ningún cargo.");
            redirigir(req, res, "/pago-qr");
        }
    }
}
