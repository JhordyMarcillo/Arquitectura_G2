package com.eurekabank.util;

import com.eurekabank.service.AutenticacionService.UsuarioSesion;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Acceso a los datos de la sesion HTTP.
 * El identificador del cliente SIEMPRE sale de la sesion, nunca de un parametro del navegador.
 */
public final class Sesion {

    public static final String USUARIO = "usuario";
    public static final String CLIENTE_ID = "clienteId";
    public static final String ROL = "rol";
    private static final String MENSAJE = "mensajeFlash";

    private Sesion() {
    }

    public static UsuarioSesion usuario(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (UsuarioSesion) session.getAttribute(USUARIO);
    }

    public static Long idCliente(HttpServletRequest request) {
        UsuarioSesion usuario = usuario(request);
        return usuario == null ? null : usuario.idCliente();
    }

    /** Nueva sesion al iniciar sesion: evita la fijacion de sesion. */
    public static void iniciar(HttpServletRequest request, UsuarioSesion usuario) {
        HttpSession anterior = request.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        HttpSession nueva = request.getSession(true);
        nueva.setAttribute(USUARIO, usuario);
        nueva.setAttribute(CLIENTE_ID, usuario.idCliente());
        nueva.setAttribute(ROL, usuario.rol());
        Csrf.token(request);
    }

    public static void cerrar(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    /** Mensaje que se muestra una sola vez despues de una redireccion (patron PRG). */
    public static void mensaje(HttpServletRequest request, String tipo, String texto) {
        request.getSession(true).setAttribute(MENSAJE, new Mensaje(tipo, texto));
    }

    public static Mensaje tomarMensaje(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Mensaje mensaje = (Mensaje) session.getAttribute(MENSAJE);
        session.removeAttribute(MENSAJE);
        return mensaje;
    }

    /** tipo: "exito", "error" o "aviso". */
    public record Mensaje(String tipo, String texto) implements java.io.Serializable {
    }
}
