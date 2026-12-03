package com.eurekabank.controller;

import com.eurekabank.service.AccesoDenegadoException;
import com.eurekabank.service.NegocioException;
import com.eurekabank.service.PagoService;
import com.eurekabank.util.Sesion;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Recibe la autorizacion del cliente y ejecuta el pago (PagoService). */
@WebServlet("/pago/confirmar")
public class ConfirmarPagoServlet extends Controlador {

    private static final Logger LOG = Logger.getLogger(ConfirmarPagoServlet.class.getName());
    private final PagoService servicio = new PagoService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long idCliente = idCliente(request);
        String clave = texto(request, "claveIdempotencia");
        String token = texto(request, "token");

        // La clave debe haber sido emitida por el servidor para este mismo QR
        Map<String, String> pendientes = PagoQRServlet.clavesPendientes(request.getSession());
        if (!token.equals(pendientes.get(clave))) {
            String yaProcesado = servicio.referenciaYaProcesada(clave, idCliente);
            if (yaProcesado != null) {
                // QR13: el formulario se envio dos veces; no se cobra otra vez
                Sesion.mensaje(request, "aviso", "Este pago ya había sido procesado. No se realizó un nuevo cobro.");
                redirigir(request, response, "/pago/comprobante?referencia=" + codificar(yaProcesado));
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Solicitud de pago no válida");
            }
            return;
        }

        try {
            Long idCuenta = entero(request, "idCuenta");
            BigDecimal importe = importe(request, "importe");
            if (idCuenta == null || importe == null) {
                throw new NegocioException("Seleccione la cuenta e ingrese un importe válido");
            }
            String referencia = servicio.procesarPago(idCliente, idCuenta, token, importe, clave);
            pendientes.remove(clave);
            redirigir(request, response, "/pago/comprobante?referencia=" + codificar(referencia));
        } catch (AccesoDenegadoException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (NegocioException e) {
            Sesion.mensaje(request, "error", "Pago rechazado: " + e.getMessage());
            redirigir(request, response, "/pago/error");
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error al procesar el pago QR", e);
            Sesion.mensaje(request, "error",
                    "No se pudo procesar el pago. La operación se revirtió y no se debitó su cuenta.");
            redirigir(request, response, "/pago/error");
        }
    }

    private static String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
