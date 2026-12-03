package com.eurekabank.model;

import java.math.BigDecimal;

/** Resultado de una conversión monetaria. Es informativa: no modifica los saldos. */
public record Conversion(BigDecimal importe, String monedaOrigen, String monedaDestino,
                         BigDecimal tasa, BigDecimal resultado, String fechaTasa) {

    public BigDecimal getImporte() { return importe; }
    public String getMonedaOrigen() { return monedaOrigen; }
    public String getMonedaDestino() { return monedaDestino; }
    public BigDecimal getTasa() { return tasa; }
    public BigDecimal getResultado() { return resultado; }
    public String getFechaTasa() { return fechaTasa; }
}
