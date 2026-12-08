package com.eurekabank.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Token CSRF por sesion. Cada formulario POST lo envia en el campo oculto "_csrf"
 * y SeguridadFiltro rechaza las peticiones que no lo traen o lo traen distinto.
 */
public final class Csrf {

    public static final String CAMPO = "_csrf";
    private static final String ATRIBUTO = "csrfToken";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Csrf() {
    }

    public static String token(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(ATRIBUTO);
        if (token == null) {
            byte[] bytes = new byte[32];
            ALEATORIO.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(ATRIBUTO, token);
        }
        return token;
    }

    public static boolean esValido(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String esperado = (String) session.getAttribute(ATRIBUTO);
        String recibido = request.getParameter(CAMPO);
        return esperado != null && recibido != null
                && MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                                         recibido.getBytes(StandardCharsets.UTF_8));
    }
}
