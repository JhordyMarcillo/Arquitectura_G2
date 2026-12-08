package com.eurekabank.controller;

import com.eurekabank.service.AutenticacionService;
import com.eurekabank.service.AutenticacionService.UsuarioSesion;
import com.eurekabank.service.NegocioException;
import com.eurekabank.util.Sesion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** RF01: inicio de sesion con usuario y contrasena (BCrypt). */
@WebServlet("/login")
public class LoginServlet extends Controlador {

    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());
    private final AutenticacionService servicio = new AutenticacionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (Sesion.usuario(request) != null) {
            redirigir(request, response, "/dashboard");
            return;
        }
        vista(request, response, "login");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = texto(request, "username");
        try {
            UsuarioSesion usuario = servicio.autenticar(username, request.getParameter("password"));
            Sesion.iniciar(request, usuario);
            redirigir(request, response, usuario.esAdministrador() ? "/admin/establecimientos" : "/dashboard");
        } catch (NegocioException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("username", username);
            vista(request, response, "login");
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "No se pudo validar el inicio de sesion", e);
            request.setAttribute("error", "El servicio no está disponible en este momento");
            request.setAttribute("username", username);
            vista(request, response, "login");
        }
    }
}
