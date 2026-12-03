package com.eurekabank.controller;

import com.eurekabank.model.Usuario;
import com.eurekabank.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/** RF01: inicio de sesión con usuario y contraseña (BCrypt). */
@WebServlet("/login")
public class LoginServlet extends Controlador {

    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (clienteId(req) != null) {
            redirigir(req, res, "/dashboard");
            return;
        }
        vista(req, res, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String username = req.getParameter("username");
        Optional<Usuario> usuario;
        try {
            usuario = auth.autenticar(username, req.getParameter("password"));
        } catch (RuntimeException e) {
            getServletContext().log("Error al autenticar", e);
            req.setAttribute("error", "No se pudo conectar con la base de datos. Intente más tarde.");
            vista(req, res, "login.jsp");
            return;
        }
        if (usuario.isEmpty()) {
            req.setAttribute("error", "Usuario o contraseña incorrectos.");
            req.setAttribute("username", username);
            vista(req, res, "login.jsp");
            return;
        }
        // Nueva sesión tras autenticar: evita la fijación de sesión
        HttpSession anterior = req.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        HttpSession s = req.getSession(true);
        s.setMaxInactiveInterval(15 * 60);
        Usuario u = usuario.get();
        s.setAttribute("clienteId", u.getCliente().getIdCliente());
        s.setAttribute("clienteNombre", u.getCliente().getNombreCompleto());
        s.setAttribute("username", u.getUsername());
        s.setAttribute("csrf", UUID.randomUUID().toString());
        redirigir(req, res, "/dashboard");
    }
}
