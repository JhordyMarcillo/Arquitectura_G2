using System.ServiceModel;
namespace TicketPremium.Comun;

public class Resultado { public bool Ok { get; set; } public string Mensaje { get; set; } = ""; }
public class Partido
{
    public string Codigo { get; set; } public string Local { get; set; } public string Visitante { get; set; }
    public DateTime FechaHora { get; set; } public string EstadioCodigo { get; set; } public string Estadio { get; set; }
    public string Ciudad { get; set; } public double Latitud { get; set; } public double Longitud { get; set; }
    /// <summary>Solo lectura, no viaja en SOAP.</summary>
    public string Grupo => Grupos.De(Local);
    public override string ToString() => $"{Codigo}  {Grupo}  {Local} vs {Visitante}  {FechaHora:dd/MM HH:mm}  {Estadio}";
}
public class Localidad
{
    public string Codigo { get; set; } public string Descripcion { get; set; } public decimal Precio { get; set; } public int Disponibles { get; set; }
    public override string ToString() => $"{Descripcion}  ${Precio:0.00}  ({Disponibles} libres)";
}
public class Asiento
{
    public string Codigo { get; set; } public string LocalidadCodigo { get; set; } public string Fila { get; set; } public int Numero { get; set; }
    public string Estado { get; set; } public decimal Precio { get; set; } public string Localidad { get; set; }
    public string Ocupante { get; set; } public string Comprador { get; set; } public string Factura { get; set; }
}
public class ItemCompra
{
    public string PartidoCodigo { get; set; } public string AsientoCodigo { get; set; }
    public string Documento { get; set; } public string Nombre { get; set; } public string Apellido { get; set; }
}
public class Totales { public decimal Subtotal { get; set; } public decimal Descuento { get; set; } public decimal Iva { get; set; } public decimal Total { get; set; } }
public class LineaFactura
{
    public string Partido { get; set; } public string PartidoCodigo { get; set; } public string Localidad { get; set; }
    public string Asiento { get; set; } public string Ocupante { get; set; } public decimal Precio { get; set; }
}
public class Factura
{
    /// <summary>Partido(s) de la factura; solo lectura, no viaja en SOAP.</summary>
    public string Partido => Lineas == null ? "" : string.Join(", ", System.Linq.Enumerable.Distinct(System.Linq.Enumerable.Select(Lineas, l => l.Partido)));

    public string Numero { get; set; } public DateTime Fecha { get; set; } public string Cliente { get; set; } public string FormaPago { get; set; }
    public string Estado { get; set; } public int CreditoCodigo { get; set; } public Totales Totales { get; set; } = new();
    public List<LineaFactura> Lineas { get; set; } = new();
}
public class ResultadoCompra : Resultado { public Factura Factura { get; set; } public string CodigoQr { get; set; } }
public class Cuota
{
    public int Numero { get; set; } public decimal Valor { get; set; } public decimal Interes { get; set; }
    public decimal Capital { get; set; } public decimal Saldo { get; set; } public DateTime FechaPago { get; set; }
}
public class Evaluacion : Resultado { public decimal MontoMaximo { get; set; } }
public class ResultadoCredito : Resultado { public int CreditoCodigo { get; set; } public List<Cuota> Cuotas { get; set; } = new(); }
public class Sesion : Resultado { public string Token { get; set; } public string Cedula { get; set; } public string Nombre { get; set; } public string Rol { get; set; } }
public class ResumenVenta { public string Localidad { get; set; } public int Vendidos { get; set; } public decimal Total { get; set; } }
public class Tabla
{
    public List<string> Columnas { get; set; } = new();
    public List<List<string>> Filas { get; set; } = new();
}
public class Conversion : Resultado { public decimal Convertido { get; set; } public decimal Tasa { get; set; } public string Fecha { get; set; } }
public class Ruta
{
    public int Numero { get; set; } public double DistanciaKm { get; set; } public double Minutos { get; set; }
    public List<string> Indicaciones { get; set; } = new(); public List<double> Trazado { get; set; } = new(); // lat,lon,lat,lon...
    public override string ToString() => $"Ruta {Numero}: {DistanciaKm:0.0} km, {Minutos:0} min";
}

[ServiceContract]
public interface IFederacion
{
    [OperationContract] List<Partido> ListarPartidosDisponibles();
    [OperationContract] List<Localidad> ListarLocalidades(string codigoPartido);
    [OperationContract] Resultado DecrementarDisponibilidad(string codigoLocalidad, List<string> asientos);
    [OperationContract] List<Asiento> ListarAsientos(string codigoPartido);
    [OperationContract] Resultado LiberarAsientos(List<string> asientos);
}

[ServiceContract]
public interface IBanco
{
    [OperationContract] Evaluacion EvaluarCredito(string cedula);
    [OperationContract] ResultadoCredito CrearCredito(string cedula, decimal monto, int plazoMeses);
    [OperationContract] List<Cuota> ConsultarAmortizacion(int codigoCredito);
    [OperationContract] Resultado AnularCredito(int codigoCredito);
}

[ServiceContract]
public interface ITicketPremium
{
    [OperationContract] Sesion Ingresar(string email, string clave);
    [OperationContract] List<Partido> Partidos(string token);
    [OperationContract] List<Localidad> Localidades(string token, string partido);
    [OperationContract] List<Asiento> Asientos(string token, string partido);
    [OperationContract] Totales Cotizar(string token, List<ItemCompra> items, string formaPago);
    [OperationContract] ResultadoCompra Comprar(string token, List<ItemCompra> items, string formaPago, int plazoMeses);
    [OperationContract] byte[] Qr(string token, string factura);
    [OperationContract] string EnlacePago(string token, string factura);
    // Sin sesion: los usa la "caja" que se abre al escanear el QR; el codigo secreto autoriza.
    [OperationContract] Factura FacturaPorQr(string factura, string codigoQr);
    [OperationContract] Resultado ConfirmarPago(string factura, string codigoQr);
    [OperationContract] List<Factura> MisCompras(string token);
    [OperationContract] List<Cuota> Amortizacion(string token, int creditoCodigo);
    [OperationContract] List<ResumenVenta> ResumenVentas(string token, string partido);
    [OperationContract] List<string> Tablas(string token);
    [OperationContract] Tabla ListarTabla(string token, string tabla);
    [OperationContract] Resultado Guardar(string token, string tabla, List<string> valores, bool nuevo);
    [OperationContract] Resultado Eliminar(string token, string tabla, string clave);
    [OperationContract] Conversion Convertir(decimal monto, string moneda);
    [OperationContract] List<Ruta> Rutas(string token, string partido, double latitud, double longitud);
    [OperationContract] List<Ruta> RutasPuntos(string token, double latOrigen, double lonOrigen, double latDestino, double lonDestino);
}
