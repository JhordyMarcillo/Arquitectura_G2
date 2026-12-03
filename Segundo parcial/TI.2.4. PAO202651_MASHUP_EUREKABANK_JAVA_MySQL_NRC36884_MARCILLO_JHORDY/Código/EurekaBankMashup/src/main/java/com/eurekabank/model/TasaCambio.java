package com.eurekabank.model;

import java.math.BigDecimal;

/** Tasa obtenida del servicio externo Frankfurter. No se guarda en MySQL. */
public record TasaCambio(String monedaBase, String monedaDestino, BigDecimal tasa, String fecha) {
}
