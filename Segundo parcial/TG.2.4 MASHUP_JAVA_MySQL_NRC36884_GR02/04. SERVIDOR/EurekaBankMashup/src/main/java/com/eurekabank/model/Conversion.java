package com.eurekabank.model;

import java.math.BigDecimal;

/** Resultado de convertir un importe con una tasa externa. Es informativo: no modifica saldos. */
public record Conversion(BigDecimal importe, String monedaOrigen, String monedaDestino,
                         BigDecimal resultado, TasaCambio tasa) {
}
