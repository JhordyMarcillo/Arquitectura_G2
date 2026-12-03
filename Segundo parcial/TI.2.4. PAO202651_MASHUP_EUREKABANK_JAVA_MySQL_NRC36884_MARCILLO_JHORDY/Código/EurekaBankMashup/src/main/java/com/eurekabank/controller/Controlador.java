package com.eurekabank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/** Utilidades comunes de los controladores: cliente de la sesión, CSRF, mensajes y vistas. */
public abstract class Controlador extends HttpServlet {

    protected static final String VISTAS = "/WEB-INF/views/";

    /** El id del cliente siempre sale de la sesión, nunca de un parámetro del navegador. */
    protected Long clienteId(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (Long) s.getAttribute("clienteId");
    }

    protected void vista(HttpServletRequest req, HttpServletResponse res, String jsp)
            throws ServletException, IOException {
        req.getRequestDispatcher(VISTAS + jsp).forward(req, res);
    }

    protected void redirigir(HttpServletRequest req, HttpServletResponse res, String ruta) throws IOException {
        res.sendRedirect(req.getContextPath() + ruta);
    }

    /** Mensaje que sobrevive a una redirección (patrón Post/Redirect/Get). */
    protected void mensaje(HttpServletRequest req, String tipo, String texto) {
        HttpSession s = req.getSession();
        s.setAttribute("flashTipo", tipo);
        s.setAttribute("flashTexto", texto);
    }

    /** Verifica el token CSRF de los formularios POST. */
    protected boolean csrfValido(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute("csrf") == null) {
            return false;
        }
        String esperado = (String) s.getAttribute("csrf");
        String recibido = req.getParameter("csrf");
        return recibido != null && MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8), recibido.getBytes(StandardCharsets.UTF_8));
    }

    protected static Long aLong(String valor) {
        try {
            return valor == null ? null : Long.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
