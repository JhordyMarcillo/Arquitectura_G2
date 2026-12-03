package com.eurekabank.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Tasa obtenida de un servicio externo. No se guarda en MySQL.
 * fuente indica de donde salio el dato ("Frankfurter" o "Frankfurter (cache)").
 */
public record TasaCambio(String monedaBase, String monedaDestino, BigDecimal tasa,
                         LocalDate fecha, String fuente) {
}
