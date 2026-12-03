package com.eurekabank.service;

import com.eurekabank.integration.FrankfurterClient;
import com.eurekabank.integration.ProveedorTasasCambio;
import com.eurekabank.integration.ProveedorTasasConCache;
import com.eurekabank.model.Conversion;
import com.eurekabank.model.TasaCambio;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;

/**
 * Conversion monetaria: combina un importe (por ejemplo el saldo guardado en MySQL)
 * con la tasa de un servicio externo. Es informativa: nunca modifica saldos.
 */
public class ConversionService {

    /** Una sola cache para toda la aplicacion (10 minutos por par de monedas). */
    private static final ProveedorTasasCambio PROVEEDOR_COMPARTIDO =
            new ProveedorTasasConCache(new FrankfurterClient(), Duration.ofMinutes(10));

    private final ProveedorTasasCambio proveedor;

    public ConversionService() {
        this(PROVEEDOR_COMPARTIDO);
    }

    /** Permite inyectar otro proveedor (por ejemplo uno falso en las pruebas). */
    public ConversionService(ProveedorTasasCambio proveedor) {
        this.proveedor = proveedor;
    }

    public Conversion convertir(BigDecimal importe, String origen, String destino) {
        if (importe == null || importe.compareTo(BigDecimal.ZERO) < 0) {
            throw new NegocioException("Importe inválido");
        }
        if (origen == null || destino == null
                || !origen.matches("[A-Z]{3}") || !destino.matches("[A-Z]{3}")) {
            throw new NegocioException("Código de moneda inválido");
        }
        if (origen.equals(destino)) {
            // Monedas iguales: no hace falta consultar la API
            TasaCambio identidad = new TasaCambio(origen, destino, BigDecimal.ONE, LocalDate.now(), "Misma moneda");
            return new Conversion(importe, origen, destino, importe.setScale(2, RoundingMode.HALF_UP), identidad);
        }
        TasaCambio tasa = proveedor.obtenerTasa(origen, destino);
        BigDecimal resultado = importe.multiply(tasa.tasa()).setScale(2, RoundingMode.HALF_UP);
        return new Conversion(importe, origen, destino, resultado, tasa);
    }
}
