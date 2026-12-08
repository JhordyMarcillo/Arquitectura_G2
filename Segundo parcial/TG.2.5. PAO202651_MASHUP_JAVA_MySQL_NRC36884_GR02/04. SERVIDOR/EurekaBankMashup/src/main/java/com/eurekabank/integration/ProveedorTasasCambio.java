package com.eurekabank.integration;

import com.eurekabank.model.TasaCambio;

/**
 * Abstraccion de cualquier fuente de tasas de cambio.
 * Polimorfismo: ConversionService trabaja con esta interfaz y no sabe si la tasa
 * viene de Frankfurter, de una cache o de otro proveedor.
 */
public interface ProveedorTasasCambio {

    TasaCambio obtenerTasa(String origen, String destino);
}
