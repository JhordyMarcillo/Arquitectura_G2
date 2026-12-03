package com.eurekabank.controller;

import com.eurekabank.model.CodigoQR;
import com.eurekabank.service.CuentaService;
import com.eurekabank.service.NegocioException;
import com.eurekabank.service.QRService;
import com.eurekabank.util.Sesion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Recibe el token leido del QR, identifica al comercio y muestra la confirmacion.
 * Aqui todavia NO se paga: el cliente revisa comercio, cuenta e importe y confirma.
 */
@WebServlet("/pago/qr")
public class PagoQRServlet extends Controlador {

    /** Claves de idempotencia emitidas por el servidor en esta sesion: clave -> token del QR. */
    static final String CLAVES_PENDIENTES = "clavesPago";

    private final QRService qrService = new QRService();
    private final CuentaService cuentas = new CuentaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = texto(request, "token").toLowerCase();
        try {
            CodigoQR qr = qrService.identificarComercio(token);

            // La clave de idempotencia la genera el servidor y queda ligada a este cliente y a este QR
            String clave = UUID.randomUUID().toString();
            clavesPendientes(request.getSession()).put(clave, token);

            request.setAttribute("establecimiento", qr.getEstablecimiento());
            request.setAttribute("cuentas", cuentas.listarCuentasActivas(idCliente(request)));
            request.setAttribute("token", token);
            request.setAttribute("claveIdempotencia", clave);
            vista(request, response, "confirmar-pago");
        } catch (NegocioException e) {
            Sesion.mensaje(request, "error", e.getMessage());
            redirigir(request, response, "/pago/error");
        }
    }

    @SuppressWarnings("unchecked")
    static Map<String, String> clavesPendientes(HttpSession session) {
        synchronized (session) {
            Map<String, String> claves = (Map<String, String>) session.getAttribute(CLAVES_PENDIENTES);
            if (claves == null) {
                claves = new ConcurrentHashMap<>();
                session.setAttribute(CLAVES_PENDIENTES, claves);
            }
            return claves;
        }
    }
}
