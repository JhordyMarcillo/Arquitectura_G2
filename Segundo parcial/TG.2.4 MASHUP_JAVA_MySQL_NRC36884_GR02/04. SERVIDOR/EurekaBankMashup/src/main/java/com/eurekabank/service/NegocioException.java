package com.eurekabank.service;

/**
 * Regla de negocio incumplida (saldo insuficiente, cuenta inactiva, QR expirado...).
 * Su mensaje se puede mostrar al cliente tal cual.
 */
public class NegocioException extends RuntimeException {

    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
