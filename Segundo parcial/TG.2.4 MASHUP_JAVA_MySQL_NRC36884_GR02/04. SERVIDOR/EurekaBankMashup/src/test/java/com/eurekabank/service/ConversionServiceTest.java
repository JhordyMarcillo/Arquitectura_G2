package com.eurekabank.service;

import static org.junit.jupiter.api.Assertions.*;

import com.eurekabank.integration.ProveedorTasasCambio;
import com.eurekabank.integration.ProveedorTasasConCache;
import com.eurekabank.integration.ServicioExternoException;
import com.eurekabank.model.Conversion;
import com.eurekabank.model.TasaCambio;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** Conversion monetaria con un proveedor falso: no depende de Internet (polimorfismo). */
class ConversionServiceTest {

    private final AtomicInteger llamadas = new AtomicInteger();

    /** Proveedor que siempre devuelve 0,86 (tasa ilustrativa de la guia). */
    private final ProveedorTasasCambio fijo = (origen, destino) -> {
        llamadas.incrementAndGet();
        return new TasaCambio(origen, destino, new BigDecimal("0.86"), LocalDate.of(2026, 11, 24), "Prueba");
    };

    @Test
    void convierteConLaTasaDelProveedor() {          // API03: 2.700 USD -> 2.322 EUR
        Conversion c = new ConversionService(fijo).convertir(new BigDecimal("2700.00"), "USD", "EUR");
        assertEquals(new BigDecimal("2322.00"), c.resultado());
        assertEquals(LocalDate.of(2026, 11, 24), c.tasa().fecha());
    }

    @Test
    void monedasIgualesDevuelvenElImporteSinConsultarLaApi() {   // API06
        Conversion c = new ConversionService(fijo).convertir(new BigDecimal("100"), "USD", "USD");
        assertEquals(new BigDecimal("100.00"), c.resultado());
        assertEquals(0, llamadas.get());
    }

    @Test
    void rechazaImporteNegativoYMonedaMalEscrita() {
        ConversionService servicio = new ConversionService(fijo);
        assertThrows(NegocioException.class, () -> servicio.convertir(new BigDecimal("-1"), "USD", "EUR"));
        assertThrows(NegocioException.class, () -> servicio.convertir(BigDecimal.TEN, "usd", "EUR"));
        assertThrows(NegocioException.class, () -> servicio.convertir(BigDecimal.TEN, "USD", "EURO"));
    }

    @Test
    void propagaLaFallaDelServicioExterno() {         // API05
        ProveedorTasasCambio caido = (o, d) -> {
            throw new ServicioExternoException("El servicio de tasas de cambio no está disponible", false, null);
        };
        ServicioExternoException e = assertThrows(ServicioExternoException.class,
                () -> new ConversionService(caido).convertir(BigDecimal.TEN, "USD", "EUR"));
        assertFalse(e.isMonedaNoAdmitida());
    }

    @Test
    void laCacheEvitaLlamadasRepetidas() {
        ProveedorTasasCambio conCache = new ProveedorTasasConCache(fijo, Duration.ofMinutes(10));
        conCache.obtenerTasa("USD", "EUR");
        TasaCambio segunda = conCache.obtenerTasa("USD", "EUR");
        assertEquals(1, llamadas.get());
        assertTrue(segunda.fuente().contains("caché"));
    }
}
