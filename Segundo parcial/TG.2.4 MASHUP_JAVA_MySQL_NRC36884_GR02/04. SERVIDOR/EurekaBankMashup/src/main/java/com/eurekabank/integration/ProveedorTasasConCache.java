package com.eurekabank.integration;

import com.eurekabank.model.TasaCambio;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Decorador con cache en memoria: guarda cada tasa unos minutos para no llamar a la
 * API en cada recarga de pagina (las tasas de referencia cambian una vez al dia).
 * Implementa la misma interfaz que el proveedor real (composicion + polimorfismo).
 */
public class ProveedorTasasConCache implements ProveedorTasasCambio {

    private record Entrada(TasaCambio tasa, Instant guardada) {
    }

    private final ProveedorTasasCambio proveedor;
    private final Duration vigencia;
    private final Map<String, Entrada> cache = new ConcurrentHashMap<>();

    public ProveedorTasasConCache(ProveedorTasasCambio proveedor, Duration vigencia) {
        this.proveedor = proveedor;
        this.vigencia = vigencia;
    }

    @Override
    public TasaCambio obtenerTasa(String origen, String destino) {
        String clave = origen + "/" + destino;
        Entrada entrada = cache.get(clave);
        if (entrada != null && entrada.guardada().plus(vigencia).isAfter(Instant.now())) {
            TasaCambio t = entrada.tasa();
            return new TasaCambio(t.monedaBase(), t.monedaDestino(), t.tasa(), t.fecha(), t.fuente() + " (caché)");
        }
        TasaCambio nueva = proveedor.obtenerTasa(origen, destino);
        cache.put(clave, new Entrada(nueva, Instant.now()));
        return nueva;
    }
}
