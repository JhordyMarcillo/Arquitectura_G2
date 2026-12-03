package com.eurekabank.controller;

import com.eurekabank.model.Cuenta;
import com.eurekabank.model.Movimiento;
import com.eurekabank.service.AccesoDenegadoException;
import com.eurekabank.service.CuentaService;
import com.eurekabank.service.NegocioException;
import com.eurekabank.util.Formatos;
import com.eurekabank.util.Sesion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * GET  /movimientos?idCuenta=..  -> historial de la cuenta (RF05, RF10)
 * POST /movimientos              -> deposito o retiro (RF06, RF07)
 * En ambos casos se verifica que la cuenta sea del cliente autenticado.
 */
@WebServlet("/movimientos")
public class MovimientoServlet extends Controlador {

    private final CuentaService servicio = new CuentaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long idCuenta = entero(request, "idCuenta");
        if (idCuenta == null) {
            redirigir(request, response, "/cuentas");
            return;
        }
        try {
            Cuenta cuenta = servicio.obtenerCuentaDelCliente(idCuenta, idCliente(request));
            request.setAttribute("cuenta", cuenta);
            request.setAttribute("movimientos", servicio.listarMovimientos(idCuenta, idCliente(request)));
            vista(request, response, "movimientos");
        } catch (AccesoDenegadoException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (NegocioException e) {
            Sesion.mensaje(request, "error", e.getMessage());
            redirigir(request, response, "/cuentas");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long idCuenta = entero(request, "idCuenta");
        BigDecimal valor = importe(request, "valor");
        String tipo = texto(request, "tipo");
        String volver = "movimientos".equals(request.getParameter("volver")) && idCuenta != null
                ? "/movimientos?idCuenta=" + idCuenta : "/cuentas";
        try {
            if (idCuenta == null) {
                throw new NegocioException("La cuenta no existe");
            }
            if (valor == null) {
                throw new NegocioException("Ingrese un valor numérico");
            }
            Movimiento movimiento;
            if (Movimiento.DEPOSITO.equals(tipo)) {
                movimiento = servicio.depositar(idCuenta, idCliente(request), valor);
            } else if (Movimiento.RETIRO.equals(tipo)) {
                movimiento = servicio.retirar(idCuenta, idCliente(request), valor);
            } else {
                throw new NegocioException("Tipo de movimiento inválido");
            }
            String operacion = Movimiento.DEPOSITO.equals(tipo) ? "Depósito" : "Retiro";
            Sesion.mensaje(request, "exito", operacion + " de " + Formatos.dinero(valor)
                    + " registrado. Nuevo saldo: " + Formatos.dinero(movimiento.getSaldoResultante()));
            redirigir(request, response, volver);
        } catch (AccesoDenegadoException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (NegocioException e) {
            Sesion.mensaje(request, "error", "Operación rechazada: " + e.getMessage());
            redirigir(request, response, volver);
        }
    }
}
