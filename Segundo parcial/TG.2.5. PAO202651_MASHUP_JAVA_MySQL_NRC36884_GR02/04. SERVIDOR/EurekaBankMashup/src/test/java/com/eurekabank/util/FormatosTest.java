package com.eurekabank.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class FormatosTest {

    @Test
    void dineroConFormatoDeEcuador() {
        assertEquals("2.700,00", Formatos.dinero(new BigDecimal("2700")));
        assertEquals("45,50", Formatos.dinero(new BigDecimal("45.5")));
    }

    @Test
    void tasaYFechas() {
        assertEquals("0,91305", Formatos.tasa(new BigDecimal("0.91305")));
        assertEquals("24/11/2026 09:15", Formatos.fechaHora(LocalDateTime.of(2026, 11, 24, 9, 15)));
        assertEquals("Pago QR salida", Formatos.etiqueta("PAGO_QR_SALIDA"));
    }
}
