namespace TicketPremium.Comun;

public static class Reglas
{
    public const decimal Iva = 0.15m, TasaAnual = 16.5m;
    static decimal R(decimal v) => Math.Round(v, 2, MidpointRounding.AwayFromZero);

    public static Totales Calcular(decimal subtotal, decimal descuentoPct)
    {
        decimal d = R(subtotal * descuentoPct / 100), iva = R((subtotal - d) * Iva);
        return new Totales { Subtotal = subtotal, Descuento = d, Iva = iva, Total = subtotal - d + iva };
    }

    /// <summary>Null si es sujeto de credito; si no, el motivo.</summary>
    public static string Motivo(bool activo, bool masculino, DateTime nacimiento, bool depositoUltimoMes, bool creditoActivo, DateTime hoy)
    {
        if (!activo) return "El cliente esta inactivo en el banco.";
        if (!depositoUltimoMes) return "No tiene depositos en el ultimo mes.";
        if (masculino && nacimiento.AddYears(25) > hoy) return "Los hombres deben tener 25 anios o mas.";
        if (creditoActivo) return "Ya tiene un credito activo.";
        return null;
    }

    public static decimal MontoMaximo(decimal promedioDepositos, decimal promedioRetiros) =>
        Math.Max(0, R((promedioDepositos - promedioRetiros) * 0.30m * 6));

    public static List<Cuota> Amortizacion(decimal monto, int plazo, DateTime inicio)
    {
        if (plazo < 3 || plazo > 18) throw new ArgumentException("El plazo debe estar entre 3 y 18 meses.");
        double i = (double)TasaAnual / 100 / 12;
        decimal cuota = R((decimal)((double)monto * i / (1 - Math.Pow(1 + i, -plazo)))), saldo = monto;
        var filas = new List<Cuota>();
        for (int k = 1; k <= plazo; k++)
        {
            decimal interes = R(saldo * (decimal)i), capital = k == plazo ? saldo : cuota - interes;
            saldo -= capital;
            filas.Add(new Cuota { Numero = k, Valor = capital + interes, Interes = interes, Capital = capital, Saldo = saldo, FechaPago = inicio.AddMonths(k) });
        }
        return filas;
    }
}
