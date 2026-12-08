namespace ec.edu.monster.modelos
{
    /// <summary>Campos comunes de toda respuesta del servicio EurekaBank.</summary>
    public class Respuesta
    {
        public string Estado { get; set; } = string.Empty;
        public string Codigo { get; set; } = string.Empty;
        public string Mensaje { get; set; } = string.Empty;

        public bool EsExito => Estado == "OK";
    }

    public class RespuestaAutenticacion : Respuesta
    {
        public string Token { get; set; } = string.Empty;
        public string Expiracion { get; set; } = string.Empty;
        public string CodigoEmpleado { get; set; } = string.Empty;
        public string NombreEmpleado { get; set; } = string.Empty;
    }

    public class RespuestaCuentas : Respuesta
    {
        public List<DatosCuenta> Cuentas { get; set; } = new();
    }

    public class RespuestaMovimientos : Respuesta
    {
        public string Cuenta { get; set; } = string.Empty;
        public string Moneda { get; set; } = string.Empty;
        public decimal Saldo { get; set; }
        public List<DatosMovimiento> Movimientos { get; set; } = new();
    }

    public class RespuestaOperacion : Respuesta
    {
        public string Cuenta { get; set; } = string.Empty;
        public decimal Saldo { get; set; }
    }

    public class DatosCuenta
    {
        public string Codigo { get; set; } = string.Empty;
        public string Cliente { get; set; } = string.Empty;
        public string Moneda { get; set; } = string.Empty;
        public decimal Saldo { get; set; }
        public string Estado { get; set; } = string.Empty;

        public bool EstaActiva => Estado == "ACTIVO";
        public string SimboloMoneda => Moneda.StartsWith("Dol", StringComparison.OrdinalIgnoreCase) ? "US$" : "S/";
    }

    public class DatosMovimiento
    {
        public int Numero { get; set; }
        public string Fecha { get; set; } = string.Empty;
        public string Tipo { get; set; } = string.Empty;
        public string Descripcion { get; set; } = string.Empty;
        public string Accion { get; set; } = string.Empty;
        public decimal Importe { get; set; }
        public string? CuentaReferencia { get; set; }

        public bool EsIngreso => Accion == "INGRESO";
        /// <summary>Importe con signo: positivo si es ingreso, negativo si es salida.</summary>
        public decimal ImporteConSigno => EsIngreso ? Importe : -Importe;
    }

    // ------------------------------------------------------------ funciones del Mashup

    public class RespuestaMonedas : Respuesta
    {
        public List<string> Monedas { get; set; } = new();
    }

    public class RespuestaConversion : Respuesta
    {
        public string De { get; set; } = string.Empty;
        public string A { get; set; } = string.Empty;
        public decimal Monto { get; set; }
        public decimal Tasa { get; set; }
        public decimal Resultado { get; set; }
        public string Fecha { get; set; } = string.Empty;
        public string? Cuenta { get; set; }
    }

    public class DatosComercio
    {
        public string Codigo { get; set; } = string.Empty;
        public string Nombre { get; set; } = string.Empty;
        public string Categoria { get; set; } = string.Empty;
        public string Cuenta { get; set; } = string.Empty;
        public string Moneda { get; set; } = string.Empty;
        public string Token { get; set; } = string.Empty;
        public string Contenido { get; set; } = string.Empty;
    }

    public class RespuestaComercios : Respuesta
    {
        public List<DatosComercio> Comercios { get; set; } = new();
    }

    public class RespuestaComercio : Respuesta
    {
        public DatosComercio? Comercio { get; set; }
    }

    public class DatosPago
    {
        public string Referencia { get; set; } = string.Empty;
        public string Comercio { get; set; } = string.Empty;
        public string CuentaOrigen { get; set; } = string.Empty;
        public string CuentaDestino { get; set; } = string.Empty;
        public decimal Importe { get; set; }
        public string Moneda { get; set; } = string.Empty;
        public string Fecha { get; set; } = string.Empty;
        public string Estado { get; set; } = string.Empty;
        public string SimboloMoneda => Moneda.StartsWith("Dol", StringComparison.OrdinalIgnoreCase) ? "US$" : "S/";
    }

    public class RespuestaPago : Respuesta
    {
        public DatosPago? Pago { get; set; }
        public decimal Saldo { get; set; }
        public bool Repetido { get; set; }
    }

    public class RespuestaPagos : Respuesta
    {
        public List<DatosPago> Pagos { get; set; } = new();
    }

    public class DatosAgencia
    {
        public string Codigo { get; set; } = string.Empty;
        public string Nombre { get; set; } = string.Empty;
        public string Direccion { get; set; } = string.Empty;
        public string Ciudad { get; set; } = string.Empty;
        public string Provincia { get; set; } = string.Empty;
        public string Telefono { get; set; } = string.Empty;
        public string Correo { get; set; } = string.Empty;
        public double Latitud { get; set; }
        public double Longitud { get; set; }
        public string Horario { get; set; } = string.Empty;
        public string Servicios { get; set; } = string.Empty;
    }

    public class RespuestaAgencias : Respuesta
    {
        public List<DatosAgencia> Agencias { get; set; } = new();
    }

    public class DatosRuta
    {
        public int Numero { get; set; }
        public double DistanciaMetros { get; set; }
        public double DuracionSegundos { get; set; }
        public bool MasRapida { get; set; }
        public bool MasCorta { get; set; }
        /// <summary>Recorrido como pares [latitud, longitud].</summary>
        public List<double[]> Trazado { get; set; } = new();
        public List<string> Indicaciones { get; set; } = new();

        public string DistanciaTexto => DistanciaMetros >= 1000
                ? (DistanciaMetros / 1000).ToString("0.0", System.Globalization.CultureInfo.InvariantCulture) + " km"
                : Math.Round(DistanciaMetros) + " m";

        public string DuracionTexto
        {
            get
            {
                int minutos = (int)Math.Round(DuracionSegundos / 60);
                return minutos >= 60 ? $"{minutos / 60} h {minutos % 60} min" : minutos + " min";
            }
        }
    }

    public class RespuestaRutas : Respuesta
    {
        public DatosAgencia? Agencia { get; set; }
        public double LatitudOrigen { get; set; }
        public double LongitudOrigen { get; set; }
        public List<DatosRuta> Rutas { get; set; } = new();
    }

    /// <summary>Error devuelto por el servicio (estado ERROR) o de comunicacion con el servidor.</summary>
    public class ExcepcionServicio : Exception
    {
        public const string SIN_CONEXION = "RED-001";

        public string Codigo { get; }

        public ExcepcionServicio(string codigo, string mensaje, Exception? causa = null) : base(mensaje, causa)
        {
            Codigo = codigo;
        }

        /// <summary>La sesion ya no es valida y hay que volver a iniciar sesion.</summary>
        public bool RequiereLogin => Codigo is "AUTH-001" or "AUTH-002";
    }
}
