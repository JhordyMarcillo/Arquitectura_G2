package com.eurekabank.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Funciones de formato que usan las vistas JSP (declaradas en WEB-INF/eurekabank.tld). */
public final class Formatos {

    private static final Locale ECUADOR = Locale.forLanguageTag("es-EC");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formatos() {
    }

    /** 2700.5 -> "2.700,50" */
    public static String dinero(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(ECUADOR));
        return formato.format(valor.setScale(2, RoundingMode.HALF_UP));
    }

    /** Tasas con hasta 6 decimales: 0.91305 -> "0,91305" */
    public static String tasa(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        DecimalFormat formato = new DecimalFormat("#,##0.######", DecimalFormatSymbols.getInstance(ECUADOR));
        return formato.format(valor);
    }

    public static String fechaHora(LocalDateTime valor) {
        return valor == null ? "" : FECHA_HORA.format(valor);
    }

    public static String fecha(LocalDate valor) {
        return valor == null ? "" : FECHA.format(valor);
    }

    /** "PAGO_QR_SALIDA" -> "Pago QR salida" */
    public static String etiqueta(String valor) {
        if (valor == null || valor.isEmpty()) {
            return "";
        }
        String texto = valor.replace('_', ' ').toLowerCase(ECUADOR).replace("qr", "QR");
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
