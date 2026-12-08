package com.eurekabank.controller;

import com.eurekabank.util.Sesion;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Cierra la sesion y regresa al inicio de sesion. */
@WebServlet("/logout")
public class LogoutServlet extends Controlador {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Sesion.cerrar(request);
        redirigir(request, response, "/login");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        doPost(request, response);
    }
}
