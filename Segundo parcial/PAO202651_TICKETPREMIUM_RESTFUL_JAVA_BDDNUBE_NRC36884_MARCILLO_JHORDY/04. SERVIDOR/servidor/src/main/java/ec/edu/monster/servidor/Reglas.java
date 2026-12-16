package ec.edu.monster.servidor;

import ec.edu.monster.comun.Modelos.Cuota;
import ec.edu.monster.comun.Modelos.Totales;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

final class Reglas {
    static final BigDecimal IVA = new BigDecimal("0.15"), TASA_ANUAL = new BigDecimal("16.5"), CIEN = new BigDecimal("100");
    private static BigDecimal r(BigDecimal v) { return v.setScale(2, RoundingMode.HALF_UP); }

    static Totales calcular(BigDecimal subtotal, BigDecimal descuentoPct) {
        Totales t = new Totales();
        t.subtotal = subtotal;
        t.descuento = r(subtotal.multiply(descuentoPct).divide(CIEN));
        t.iva = r(subtotal.subtract(t.descuento).multiply(IVA));
        t.total = subtotal.subtract(t.descuento).add(t.iva);
        return t;
    }
    /** Null si es sujeto de credito; si no, el motivo. */
    static String motivo(boolean activo, boolean masculino, LocalDate nacimiento, boolean depositoUltimoMes, boolean creditoActivo, LocalDate hoy) {
        if (!activo) return "El cliente esta inactivo en el banco.";
        if (!depositoUltimoMes) return "No tiene depositos en el ultimo mes.";
        if (masculino && nacimiento.plusYears(25).isAfter(hoy)) return "Los hombres deben tener 25 anios o mas.";
        if (creditoActivo) return "Ya tiene un credito activo.";
        return null;
    }
    /** ((promedio depositos - promedio retiros) x 30%) x 6 */
    static BigDecimal montoMaximo(BigDecimal depositos, BigDecimal retiros) {
        return r(depositos.subtract(retiros).multiply(new BigDecimal("0.30")).multiply(new BigDecimal("6"))).max(BigDecimal.ZERO);
    }
    static List<Cuota> amortizacion(BigDecimal monto, int plazo, LocalDate inicio) {
        if (plazo < 3 || plazo > 18) throw new Fallo(400, "El plazo debe estar entre 3 y 18 meses.");
        double i = TASA_ANUAL.doubleValue() / 100 / 12;
        BigDecimal cuota = r(BigDecimal.valueOf(monto.doubleValue() * i / (1 - Math.pow(1 + i, -plazo)))), saldo = monto;
        List<Cuota> filas = new ArrayList<>();
        for (int k = 1; k <= plazo; k++) {
            Cuota q = new Cuota();
            q.numero = k;
            q.interes = r(saldo.multiply(BigDecimal.valueOf(i)));
            q.capital = k == plazo ? saldo : cuota.subtract(q.interes);
            saldo = saldo.subtract(q.capital);
            q.valor = q.capital.add(q.interes); q.saldo = saldo; q.fechaPago = inicio.plusMonths(k).toString();
            filas.add(q);
        }
        return filas;
    }
}
