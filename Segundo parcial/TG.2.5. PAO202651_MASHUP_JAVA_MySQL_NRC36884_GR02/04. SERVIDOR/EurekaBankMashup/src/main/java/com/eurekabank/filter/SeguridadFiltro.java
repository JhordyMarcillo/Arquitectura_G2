package com.eurekabank.filter;

import com.eurekabank.service.AutenticacionService.UsuarioSesion;
import com.eurekabank.util.Csrf;
import com.eurekabank.util.Sesion;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Filtro unico de seguridad:
 *  1. Cabeceras de proteccion en todas las respuestas.
 *  2. Rutas privadas solo con sesion; /admin y /qr solo para el rol ADMIN.
 *  3. Todo POST debe traer el token CSRF de la sesion.
 */
@WebFilter("/*")
public class SeguridadFiltro extends HttpFilter {

    /** Rutas que no necesitan sesion. */
    private static final List<String> PUBLICAS = List.of(
            "/login", "/logout", "/agencias", "/api/agencias", "/css/", "/js/", "/img/", "/favicon");

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "same-origin");

        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        boolean publica = PUBLICAS.stream().anyMatch(ruta::startsWith);
        UsuarioSesion usuario = Sesion.usuario(request);

        if (!publica && usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        boolean soloAdmin = ruta.startsWith("/admin") || ruta.startsWith("/qr/");
        if (soloAdmin && !usuario.esAdministrador()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if ("POST".equals(request.getMethod()) && !Csrf.esValido(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token CSRF no válido");
            return;
        }
        if (!ruta.startsWith("/css/") && !ruta.startsWith("/js/") && !ruta.startsWith("/img/")) {
            response.setHeader("Cache-Control", "no-store");
            request.setAttribute("csrf", Csrf.token(request));
            request.setAttribute("usuarioSesion", usuario);
        }
        chain.doFilter(request, response);
    }
}
