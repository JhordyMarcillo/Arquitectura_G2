package com.eurekabank.service;

import static org.junit.jupiter.api.Assertions.*;

import com.eurekabank.integration.FrankfurterClient;
import com.eurekabank.model.Conversion;
import com.eurekabank.model.Cuenta;
import com.eurekabank.model.TasaCambio;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Pruebas de las reglas de negocio de la Parte 1 (no necesitan base de datos ni Internet). */
class ReglasNegocioTest {

    /** Cliente externo simulado: siempre devuelve la misma tasa. */
    static class FrankfurterFalso extends FrankfurterClient {
        int llamadas = 0;
        @Override
        public TasaCambio obtenerTasa(String origen, String destino) {
            llamadas++;
            return new TasaCambio(origen, destino, new BigDecimal("0.86"), "2026-11-24");
        }
    }

    @Test
    void valorDebeSerPositivo() {
        assertThrows(IllegalArgumentException.class, () -> CuentaService.validarValor(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> CuentaService.validarValor(new BigDecimal("-5")));
        assertThrows(IllegalArgumentException.class, () -> CuentaService.validarValor(null));
    }

    @Test
    void valorAdmiteMaximoDosDecimales() {
        assertThrows(IllegalArgumentException.class, () -> CuentaService.validarValor(new BigDecimal("10.555")));
        assertEquals(new BigDecimal("10.50"), CuentaService.validarValor(new BigDecimal("10.5")));
    }

    @Test
    void valorNoSuperaElMaximoPorOperacion() {
        assertThrows(IllegalArgumentException.class, () -> CuentaService.validarValor(new BigDecimal("10000.01")));
        assertEquals(new BigDecimal("10000.00"), CuentaService.validarValor(new BigDecimal("10000")));
    }

    @Test
    void cuentaInactivaNoOpera() {
        Cuenta c = new Cuenta();
        c.setEstado("INACTIVA");
        assertThrows(IllegalArgumentException.class, () -> CuentaService.validarCuenta(c));
        assertThrows(IllegalArgumentException.class, () -> CuentaService.validarCuenta(null));
        c.setEstado("ACTIVA");
        assertDoesNotThrow(() -> CuentaService.validarCuenta(c));
    }

    @Test
    void conversionUsaLaTasaExternaYRedondea() {
        FrankfurterFalso api = new FrankfurterFalso();
        Conversion c = new ConversionService(api).convertir(new BigDecimal("2500"), "usd", "eur");
        assertEquals(new BigDecimal("2150.00"), c.resultado()); // 2500 x 0,86
        assertEquals("USD", c.monedaOrigen());
        assertEquals("EUR", c.monedaDestino());
        assertEquals(1, api.llamadas);
    }

    @Test
    void mismaMonedaNoLlamaAlServicioExterno() {
        FrankfurterFalso api = new FrankfurterFalso();
        Conversion c = new ConversionService(api).convertir(new BigDecimal("12.345"), "USD", "USD");
        assertEquals(new BigDecimal("12.35"), c.resultado());
        assertEquals(0, api.llamadas);
    }

    @Test
    void monedasInvalidasSeRechazan() {
        ConversionService s = new ConversionService(new FrankfurterFalso());
        assertThrows(IllegalArgumentException.class, () -> s.convertir(BigDecimal.TEN, "US1", "EUR"));
        assertThrows(IllegalArgumentException.class, () -> s.convertir(BigDecimal.TEN, "USD", null));
        assertThrows(IllegalArgumentException.class, () -> s.convertir(new BigDecimal("-1"), "USD", "EUR"));
    }
}
