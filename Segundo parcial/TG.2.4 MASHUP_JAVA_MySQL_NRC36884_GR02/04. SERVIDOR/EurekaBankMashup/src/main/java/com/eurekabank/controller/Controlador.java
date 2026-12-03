package com.eurekabank.controller;

import com.eurekabank.util.Sesion;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * Clase base de los controladores (herencia): reune lo que todos repiten
 * (mostrar una vista, redirigir, leer numeros del formulario y el cliente de la sesion).
 */
public abstract class Controlador extends HttpServlet {

    protected void vista(HttpServletRequest request, HttpServletResponse response, String nombre)
            throws ServletException, IOException {
        request.setAttribute("mensaje", Sesion.tomarMensaje(request));
        request.getRequestDispatcher("/WEB-INF/views/" + nombre + ".jsp").forward(request, response);
    }

    protected void redirigir(HttpServletRequest request, HttpServletResponse response, String ruta)
            throws IOException {
        response.sendRedirect(request.getContextPath() + ruta);
    }

    protected Long idCliente(HttpServletRequest request) {
        return Sesion.idCliente(request);
    }

    /** Numero entero del formulario; null si no es valido. */
    protected Long entero(HttpServletRequest request, String parametro) {
        try {
            return Long.valueOf(request.getParameter(parametro).trim());
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Importe del formulario; null si no es un numero. */
    protected BigDecimal importe(HttpServletRequest request, String parametro) {
        try {
            return new BigDecimal(request.getParameter(parametro).trim().replace(',', '.'));
        } catch (RuntimeException e) {
            return null;
        }
    }

    protected String texto(HttpServletRequest request, String parametro) {
        String valor = request.getParameter(parametro);
        return valor == null ? "" : valor.trim();
    }
}
