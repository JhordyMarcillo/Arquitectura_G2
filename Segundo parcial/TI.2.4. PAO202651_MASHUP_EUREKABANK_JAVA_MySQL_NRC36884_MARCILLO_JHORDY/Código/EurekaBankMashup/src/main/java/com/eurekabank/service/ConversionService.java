package com.eurekabank.service;

import com.eurekabank.integration.FrankfurterClient;
import com.eurekabank.model.Conversion;
import com.eurekabank.model.TasaCambio;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

/** Mashup: combina el saldo de MySQL con la tasa de Frankfurter. Es informativo, no cambia saldos. */
public class ConversionService {

    /** Monedas que ofrece la pantalla (todas existen en Frankfurter). */
    public static final List<String> MONEDAS = List.of("USD", "EUR", "GBP", "JPY", "CAD", "MXN", "COP", "BRL", "CHF", "CNY");

    private final FrankfurterClient api;

    public ConversionService() {
        this(new FrankfurterClient());
    }

    ConversionService(FrankfurterClient api) {
        this.api = api;
    }

    public Conversion convertir(BigDecimal importe, String origen, String destino) {
        if (importe == null || importe.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Importe inválido");
        }
        String o = normalizar(origen);
        String d = normalizar(destino);
        if (o.equals(d)) {
            BigDecimal mismo = importe.setScale(2, RoundingMode.HALF_UP);
            return new Conversion(importe, o, d, BigDecimal.ONE, mismo, "");
        }
        TasaCambio tasa = api.obtenerTasa(o, d);
        BigDecimal resultado = importe.multiply(tasa.tasa()).setScale(2, RoundingMode.HALF_UP);
        return new Conversion(importe, o, d, tasa.tasa(), resultado, tasa.fecha());
    }

    static String normalizar(String moneda) {
        if (moneda == null) {
            throw new IllegalArgumentException("Código de moneda inválido");
        }
        String m = moneda.trim().toUpperCase(Locale.ROOT);
        if (!m.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Código de moneda inválido");
        }
        return m;
    }
}
