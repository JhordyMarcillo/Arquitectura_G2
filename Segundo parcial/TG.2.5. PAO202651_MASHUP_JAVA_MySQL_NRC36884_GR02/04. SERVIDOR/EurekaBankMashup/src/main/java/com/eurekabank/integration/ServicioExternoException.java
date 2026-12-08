package com.eurekabank.integration;

/** Un servicio externo (Frankfurter) no respondio o respondio con error. */
public class ServicioExternoException extends RuntimeException {

    private final boolean monedaNoAdmitida;

    public ServicioExternoException(String mensaje, boolean monedaNoAdmitida, Throwable causa) {
        super(mensaje, causa);
        this.monedaNoAdmitida = monedaNoAdmitida;
    }

    /** true cuando la API respondio, pero no conoce la moneda pedida. */
    public boolean isMonedaNoAdmitida() {
        return monedaNoAdmitida;
    }
}
