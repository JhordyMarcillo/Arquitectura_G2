using ec.edu.monster.integracion;
using ec.edu.monster.modelos.utilidades;
using ec.edu.monster.servicios;
using Xunit;

public class FuncionesMashupTest
{
    private const string TOKEN = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";

    [Theory]
    [InlineData(TOKEN)]
    [InlineData("EUREKABANK|PAY|" + TOKEN)]
    [InlineData("  EUREKABANK|PAY|A3F15D8E-9A21-4E72-8D51-3C7F6B2A91D0  ")]
    public void ExtraeElTokenDelQr(string contenido)
    {
        Assert.Equal(TOKEN, ServicioPagosQR.ExtraerToken(contenido));
    }

    [Theory]
    [InlineData(null)]
    [InlineData("")]
    [InlineData("hola")]
    [InlineData("EUREKABANK|PAY|no-es-un-uuid")]
    public void QrMalFormadoLanzaQR002(string? contenido)
    {
        ExcepcionNegocio e = Assert.Throws<ExcepcionNegocio>(() => ServicioPagosQR.ExtraerToken(contenido));
        Assert.Equal(CodigosRespuesta.QR_INVALIDO, e.Codigo);
    }

    [Fact]
    public void MonedaNoSoportadaLanzaDATA001()
    {
        ExcepcionNegocio e = Assert.Throws<ExcepcionNegocio>(() => ClienteFrankfurter.Validar("XXX"));
        Assert.Equal(CodigosRespuesta.DATOS_INCONSISTENTES, e.Codigo);
    }

    [Fact]
    public void MismaMonedaNoConsultaLaApiYDevuelveTasaUno()
    {
        RespuestaTasa tasa = new ClienteFrankfurter().ObtenerTasa("usd", "USD");
        Assert.Equal(1m, tasa.Tasa);
    }

    private class FrankfurterFalso : ClienteFrankfurter
    {
        public override RespuestaTasa ObtenerTasa(string de, string a) => new() { De = de, A = a, Tasa = 0.5m, Fecha = "2026-12-01" };
    }

    [Fact]
    public void ConversionRedondeaADosDecimales()
    {
        RespuestaConversion r = new ServicioConversion(new FrankfurterFalso())
                .Convertir(new SolicitudConversion { De = "USD", A = "EUR", Monto = 10.55m });
        Assert.Equal(5.28m, r.Resultado); // 10.55 * 0.5 = 5.275 -> 5.28
        Assert.Equal(0.5m, r.Tasa);
    }

    [Fact]
    public void ConversionExigeImporteValido()
    {
        ExcepcionNegocio e = Assert.Throws<ExcepcionNegocio>(() => new ServicioConversion(new FrankfurterFalso())
                .Convertir(new SolicitudConversion { De = "USD", A = "EUR", Monto = 0 }));
        Assert.Equal(CodigosRespuesta.DATOS_INCONSISTENTES, e.Codigo);
    }
}
