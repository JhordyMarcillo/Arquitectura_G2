package com.eurekabank.controller;

import com.eurekabank.model.CodigoQR;
import com.eurekabank.model.Establecimiento;
import com.eurekabank.service.EstablecimientoService;
import com.eurekabank.service.NegocioException;
import com.eurekabank.service.QRService;
import com.eurekabank.util.Sesion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Modulo del administrador: registrar comercios (RF11) y generar sus codigos QR (RF12).
 * El acceso esta restringido al rol ADMIN en SeguridadFiltro.
 */
@WebServlet("/admin/establecimientos")
public class AdminEstablecimientosServlet extends Controlador {

    private final EstablecimientoService establecimientos = new EstablecimientoService();
    private final QRService qr = new QRService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("establecimientos", establecimientos.listar());
        request.setAttribute("codigos", qr.listarCodigos());
        vista(request, response, "admin-establecimientos");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if ("registrar".equals(request.getParameter("accion"))) {
                Establecimiento nuevo = establecimientos.registrar(texto(request, "nombre"), texto(request, "ruc"),
                        texto(request, "direccion"), texto(request, "telefono"), texto(request, "correo"),
                        texto(request, "numeroCuenta"));
                Sesion.mensaje(request, "exito", "Establecimiento " + nuevo.getNombre() + " registrado.");
            } else {
                Long idEstablecimiento = entero(request, "idEstablecimiento");
                Long dias = entero(request, "diasVigencia");
                if (idEstablecimiento == null) {
                    throw new NegocioException("Seleccione un establecimiento");
                }
                CodigoQR codigo = qr.generarCodigo(idEstablecimiento, dias == null ? null : dias.intValue());
                Sesion.mensaje(request, "exito", "Código QR #" + codigo.getIdQR() + " generado.");
            }
        } catch (NegocioException e) {
            Sesion.mensaje(request, "error", e.getMessage());
        }
        redirigir(request, response, "/admin/establecimientos");
    }
}
