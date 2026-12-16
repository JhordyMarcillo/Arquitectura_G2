using TicketPremium.Comun;
using Xunit;

public class ReglasTests
{
    static readonly DateTime Hoy = new(2026, 6, 24);

    [Fact]
    public void Amortizacion_del_enunciado_450_a_6_meses()
    {
        var t = Reglas.Amortizacion(450, 6, Hoy);
        Assert.Equal(78.65m, t[0].Valor);
        Assert.Equal(6.19m, t[0].Interes);
        Assert.Equal(72.46m, t[0].Capital);
        Assert.Equal(377.54m, t[0].Saldo);
        Assert.Equal(0m, t[^1].Saldo);
        Assert.Equal(450m, t.Sum(c => c.Capital));
    }

    [Theory]
    [InlineData(2)]
    [InlineData(19)]
    public void Plazo_fuera_de_rango(int meses) => Assert.Throws<ArgumentException>(() => Reglas.Amortizacion(100, meses, Hoy));

    [Fact]
    public void Monto_maximo_es_30_por_ciento_de_la_diferencia_por_6() => Assert.Equal(3600m, Reglas.MontoMaximo(3000, 1000));

    [Fact]
    public void Sujeto_de_credito()
    {
        var adulto = new DateTime(1980, 1, 1);
        Assert.Null(Reglas.Motivo(true, true, adulto, true, false, Hoy));
        Assert.Contains("25", Reglas.Motivo(true, true, new DateTime(2004, 1, 10), true, false, Hoy));
        Assert.Null(Reglas.Motivo(true, false, new DateTime(2004, 1, 10), true, false, Hoy));
        Assert.Contains("depositos", Reglas.Motivo(true, true, adulto, false, false, Hoy));
        Assert.Contains("credito activo", Reglas.Motivo(true, true, adulto, true, true, Hoy));
    }

    [Fact]
    public void Descuento_antes_del_IVA()
    {
        var t = Reglas.Calcular(200, 12);
        Assert.Equal(24m, t.Descuento);
        Assert.Equal(26.40m, t.Iva);
        Assert.Equal(202.40m, t.Total);
    }
}
