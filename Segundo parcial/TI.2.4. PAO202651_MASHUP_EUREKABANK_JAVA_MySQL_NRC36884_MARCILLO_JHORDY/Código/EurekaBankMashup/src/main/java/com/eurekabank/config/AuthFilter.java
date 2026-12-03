package com.eurekabank.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Protege todas las páginas privadas: sin sesión, se redirige al login. */
@WebFilter(urlPatterns = {"/dashboard", "/cuentas", "/movimientos", "/movimientos/*", "/conversion",
        "/pago/*", "/pago-qr", "/pagos/*", "/qr/*", "/establecimientos", "/agencias", "/api/*"})
public class AuthFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("clienteId") == null) {
            if (req.getRequestURI().startsWith(req.getContextPath() + "/api/")) {
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                res.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }
        res.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, res);
    }
}
