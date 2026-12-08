package com.eurekabank.service;

/** El cliente intento usar una cuenta, pago o comprobante que no le pertenece (HTTP 403). */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
