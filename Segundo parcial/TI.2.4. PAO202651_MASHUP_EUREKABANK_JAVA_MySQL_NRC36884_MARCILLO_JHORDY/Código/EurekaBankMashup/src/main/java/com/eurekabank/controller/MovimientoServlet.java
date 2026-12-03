package com.eurekabank.controller;

import com.eurekabank.repository.CuentaRepository;
import com.eurekabank.service.CuentaService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

/** RF06 y RF07: registra depósitos y retiros simulados. */
@WebServlet("/movimientos")
public class MovimientoServlet extends Controlador {

    private final CuentaService servicio = new CuentaService();
    private final CuentaRepository cuentas = new CuentaRepository();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!csrfValido(req)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            Long idCuenta = Long.valueOf(req.getParameter("idCuenta"));
            String tipo = req.getParameter("tipo");
            BigDecimal valor = new BigDecimal(req.getParameter("valor").trim());

            // La cuenta debe pertenecer al cliente autenticado
            if (!cuentas.perteneceAlCliente(idCuenta, clienteId(req))) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            BigDecimal saldo;
            if ("DEPOSITO".equals(tipo)) {
                saldo = servicio.depositar(idCuenta, valor);
            } else if ("RETIRO".equals(tipo)) {
                saldo = servicio.retirar(idCuenta, valor);
            } else {
                throw new IllegalArgumentException("Tipo de movimiento inválido");
            }
            mensaje(req, "exito", ("DEPOSITO".equals(tipo) ? "Depósito" : "Retiro")
                    + " registrado. Nuevo saldo: USD " + saldo.toPlainString());
        } catch (IllegalArgumentException e) {
            // Corrección del taller: NumberFormatException hereda de IllegalArgumentException,
            // por eso no pueden ir juntas en un multi-catch; basta con capturar la clase padre.
            String texto = (e instanceof NumberFormatException || e.getMessage() == null)
                    ? "El valor ingresado no es un número válido." : e.getMessage();
            mensaje(req, "error", texto);
        } catch (NullPointerException e) {
            mensaje(req, "error", "Faltan datos en el formulario.");
        } catch (RuntimeException e) {
            getServletContext().log("Error al registrar el movimiento", e);
            mensaje(req, "error", "No se pudo registrar la operación. Intente nuevamente.");
        }
        redirigir(req, res, "/cuentas");
    }
}
