using System.Runtime.Serialization;

namespace ec.edu.monster.servicios
{
    [DataContract(Name = "RespuestaMonedas", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapRespuestaMonedas : SoapRespuesta
    {
        [DataMember(Name = "monedas", Order = 1)] public List<string> Monedas { get; set; } = new();
    }

    [DataContract(Name = "RespuestaTasa", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapRespuestaTasa : SoapRespuesta
    {
        [DataMember(Name = "de", Order = 1)] public string De { get; set; } = string.Empty;
        [DataMember(Name = "a", Order = 2)] public string A { get; set; } = string.Empty;
        [DataMember(Name = "tasa", Order = 3)] public decimal Tasa { get; set; }
        [DataMember(Name = "fecha", Order = 4)] public string Fecha { get; set; } = string.Empty;
    }

    [DataContract(Name = "RespuestaConversion", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapRespuestaConversion : SoapRespuesta
    {
        [DataMember(Name = "de", Order = 1)] public string De { get; set; } = string.Empty;
        [DataMember(Name = "a", Order = 2)] public string A { get; set; } = string.Empty;
        [DataMember(Name = "monto", Order = 3)] public decimal Monto { get; set; }
        [DataMember(Name = "tasa", Order = 4)] public decimal Tasa { get; set; }
        [DataMember(Name = "resultado", Order = 5)] public decimal Resultado { get; set; }
        [DataMember(Name = "fecha", Order = 6)] public string Fecha { get; set; } = string.Empty;
        [DataMember(Name = "cuenta", Order = 7)] public string? Cuenta { get; set; }
    }

    [DataContract(Name = "DatosComercio", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapDatosComercio
    {
        [DataMember(Name = "codigo", Order = 1)] public string Codigo { get; set; } = string.Empty;
        [DataMember(Name = "nombre", Order = 2)] public string Nombre { get; set; } = string.Empty;
        [DataMember(Name = "categoria", Order = 3)] public string Categoria { get; set; } = string.Empty;
        [DataMember(Name = "cuenta", Order = 4)] public string Cuenta { get; set; } = string.Empty;
        [DataMember(Name = "moneda", Order = 5)] public string Moneda { get; set; } = string.Empty;
        [DataMember(Name = "token", Order = 6)] public string Token { get; set; } = string.Empty;
        [DataMember(Name = "contenido", Order = 7)] public string Contenido { get; set; } = string.Empty;
    }

    [DataContract(Name = "RespuestaComercios", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapRespuestaComercios : SoapRespuesta
    {
        [DataMember(Name = "comercios", Order = 1)] public List<SoapDatosComercio> Comercios { get; set; } = new();
    }

    [DataContract(Name = "RespuestaComercio", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapRespuestaComercio : SoapRespuesta
    {
        [DataMember(Name = "comercio", Order = 1)] public SoapDatosComercio? Comercio { get; set; }
    }

    [DataContract(Name = "DatosPago", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapDatosPago
    {
        [DataMember(Name = "referencia", Order = 1)] public string Referencia { get; set; } = string.Empty;
        [DataMember(Name = "comercio", Order = 2)] public string Comercio { get; set; } = string.Empty;
        [DataMember(Name = "cuentaOrigen", Order = 3)] public string CuentaOrigen { get; set; } = string.Empty;
        [DataMember(Name = "cuentaDestino", Order = 4)] public string CuentaDestino { get; set; } = string.Empty;
        [DataMember(Name = "importe", Order = 5)] public decimal Importe { get; set; }
        [DataMember(Name = "moneda", Order = 6)] public string Moneda { get; set; } = string.Empty;
        [DataMember(Name = "fecha", Order = 7)] public string Fecha { get; set; } = string.Empty;
        [DataMember(Name = "estado", Order = 8)] public string Estado { get; set; } = string.Empty;
    }

    [DataContract(Name = "RespuestaPago", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapRespuestaPago : SoapRespuesta
    {
        [DataMember(Name = "pago", Order = 1)] public SoapDatosPago? Pago { get; set; }
        [DataMember(Name = "saldo", Order = 2)] public decimal Saldo { get; set; }
        [DataMember(Name = "repetido", Order = 3)] public bool Repetido { get; set; }
    }

    [DataContract(Name = "RespuestaPagos", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapRespuestaPagos : SoapRespuesta
    {
        [DataMember(Name = "pagos", Order = 1)] public List<SoapDatosPago> Pagos { get; set; } = new();
    }

    [DataContract(Name = "RespuestaImagen", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapRespuestaImagen : SoapRespuesta
    {
        [DataMember(Name = "imagen", Order = 1)] public byte[] Imagen { get; set; } = Array.Empty<byte>();
    }

    [DataContract(Name = "DatosAgencia", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapDatosAgencia
    {
        [DataMember(Name = "codigo", Order = 1)] public string Codigo { get; set; } = string.Empty;
        [DataMember(Name = "nombre", Order = 2)] public string Nombre { get; set; } = string.Empty;
        [DataMember(Name = "direccion", Order = 3)] public string Direccion { get; set; } = string.Empty;
        [DataMember(Name = "ciudad", Order = 4)] public string Ciudad { get; set; } = string.Empty;
        [DataMember(Name = "provincia", Order = 5)] public string Provincia { get; set; } = string.Empty;
        [DataMember(Name = "telefono", Order = 6)] public string Telefono { get; set; } = string.Empty;
        [DataMember(Name = "correo", Order = 7)] public string Correo { get; set; } = string.Empty;
        [DataMember(Name = "latitud", Order = 8)] public double Latitud { get; set; }
        [DataMember(Name = "longitud", Order = 9)] public double Longitud { get; set; }
        [DataMember(Name = "horario", Order = 10)] public string Horario { get; set; } = string.Empty;
        [DataMember(Name = "servicios", Order = 11)] public string Servicios { get; set; } = string.Empty;
    }

    [DataContract(Name = "RespuestaAgencias", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapRespuestaAgencias : SoapRespuesta
    {
        [DataMember(Name = "agencias", Order = 1)] public List<SoapDatosAgencia> Agencias { get; set; } = new();
    }

    [DataContract(Name = "DatosRuta", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapDatosRuta
    {
        [DataMember(Name = "numero", Order = 1)] public int Numero { get; set; }
        [DataMember(Name = "distanciaMetros", Order = 2)] public double DistanciaMetros { get; set; }
        [DataMember(Name = "duracionSegundos", Order = 3)] public double DuracionSegundos { get; set; }
        [DataMember(Name = "masRapida", Order = 4)] public bool MasRapida { get; set; }
        [DataMember(Name = "masCorta", Order = 5)] public bool MasCorta { get; set; }
        [DataMember(Name = "trazado", Order = 6)] public List<double[]> Trazado { get; set; } = new();
        [DataMember(Name = "indicaciones", Order = 7)] public List<string> Indicaciones { get; set; } = new();
    }

    [DataContract(Name = "RespuestaRutas", Namespace = MensajesSoap.ESPACIO_NOMBRES)]
    public class SoapRespuestaRutas : SoapRespuesta
    {
        [DataMember(Name = "agencia", Order = 1)] public SoapDatosAgencia? Agencia { get; set; }
        [DataMember(Name = "latitudOrigen", Order = 2)] public double LatitudOrigen { get; set; }
        [DataMember(Name = "longitudOrigen", Order = 3)] public double LongitudOrigen { get; set; }
        [DataMember(Name = "rutas", Order = 4)] public List<SoapDatosRuta> Rutas { get; set; } = new();
    }

}
