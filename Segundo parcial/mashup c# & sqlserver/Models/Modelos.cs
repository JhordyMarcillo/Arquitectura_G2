using System.ComponentModel.DataAnnotations;

namespace EurekaBank.Models
{
    public class ExcepcionNegocio(string mensaje) : Exception(mensaje);

    /// <summary>Abstraccion y herencia: datos comunes de toda persona registrada.</summary>
    public abstract class Persona
    {
        [Required(ErrorMessage = "Ingrese la identificacion")]
        [RegularExpression("[0-9]{10,13}", ErrorMessage = "La identificacion tiene de 10 a 13 digitos")]
        public string Identificacion { get; set; } = "";

        [Required(ErrorMessage = "Ingrese el nombre"), StringLength(80)]
        public string Nombre { get; set; } = "";

        [Required(ErrorMessage = "Ingrese el apellido"), StringLength(80)]
        public string Apellido { get; set; } = "";

        [Required(ErrorMessage = "Ingrese el correo"), EmailAddress(ErrorMessage = "Correo no valido"), StringLength(120)]
        public string Correo { get; set; } = "";

        [StringLength(20)]
        public string? Telefono { get; set; }

        public string NombreCompleto => $"{Nombre} {Apellido}";
    }

    public class Cliente : Persona
    {
        public long IdCliente { get; set; }
        public DateTime FechaRegistro { get; set; }
        public Usuario? Usuario { get; set; }
        public List<Cuenta> Cuentas { get; set; } = new();
    }

    public class Usuario
    {
        public const string ADMIN = "ADMIN", CLIENTE = "CLIENTE";

        public long IdUsuario { get; set; }
        public long IdCliente { get; set; }
        public Cliente? Cliente { get; set; }
        public string Username { get; set; } = "";
        public string PasswordHash { get; set; } = "";
        public string Rol { get; set; } = CLIENTE;
        public bool Activo { get; set; } = true;
    }

    public class Cuenta
    {
        public long IdCuenta { get; set; }
        public long IdCliente { get; set; }
        public Cliente? Cliente { get; set; }
        public string NumeroCuenta { get; set; } = "";
        public string Tipo { get; set; } = "AHORROS";
        /// <summary>Encapsulamiento: el saldo solo cambia por los servicios (en la base, con transaccion).</summary>
        public decimal Saldo { get; private set; }
        public string Moneda { get; set; } = "USD";
        public string Estado { get; set; } = "ACTIVA";
        public List<Movimiento> Movimientos { get; set; } = new();

        public void SaldoInicial(decimal valor) => Saldo = valor;
    }

    public class Movimiento
    {
        public long IdMovimiento { get; set; }
        public long IdCuenta { get; set; }
        public Cuenta? Cuenta { get; set; }
        public string Tipo { get; set; } = "";
        public decimal Valor { get; set; }
        public DateTime Fecha { get; set; }
        public string? Descripcion { get; set; }
        public decimal SaldoResultante { get; set; }
    }

    /// <summary>Polimorfismo: cada operacion decide como afecta al saldo.</summary>
    public abstract class Operacion
    {
        public abstract string Tipo { get; }
        public abstract decimal Efecto(decimal valor);

        public static Operacion Crear(string tipo) => tipo switch
        {
            "DEPOSITO" => new Deposito(),
            "RETIRO" => new Retiro(),
            _ => throw new ExcepcionNegocio("Tipo de operacion no valido")
        };
    }

    public sealed class Deposito : Operacion
    {
        public override string Tipo => "DEPOSITO";
        public override decimal Efecto(decimal valor) => valor;
    }

    public sealed class Retiro : Operacion
    {
        public override string Tipo => "RETIRO";
        public override decimal Efecto(decimal valor) => -valor;
    }

    public class Agencia
    {
        public int IdAgencia { get; set; }
        public string Codigo { get; set; } = "";
        public string Nombre { get; set; } = "";
        public string Direccion { get; set; } = "";
        public string Ciudad { get; set; } = "";
        public string Provincia { get; set; } = "";
        public string Telefono { get; set; } = "";
        public string Correo { get; set; } = "";
        public double Latitud { get; set; }
        public double Longitud { get; set; }
        public string Horario { get; set; } = "";
        public string Servicios { get; set; } = "";
        public bool Activa { get; set; } = true;
    }

    public class Establecimiento
    {
        public int IdEstablecimiento { get; set; }
        [StringLength(150)] public string NombreComercial { get; set; } = "";
        [StringLength(13)] public string IdentificacionTributaria { get; set; } = "";
        [StringLength(200)] public string Direccion { get; set; } = "";
        [StringLength(100)] public string Correo { get; set; } = "";
        public bool Activo { get; set; } = true;
        public long IdCuentaReceptora { get; set; }
        public Cuenta? CuentaReceptora { get; set; }
    }

    public class SolicitudPagoQR
    {
        public int IdSolicitud { get; set; }
        [StringLength(64)] public string Token { get; set; } = "";
        public int IdEstablecimiento { get; set; }
        public Establecimiento? Establecimiento { get; set; }
        public decimal Importe { get; set; }
        [StringLength(3)] public string Moneda { get; set; } = "USD";
        public DateTime FechaCreacionUtc { get; set; }
        public DateTime FechaExpiracionUtc { get; set; }
        public bool Pagada { get; set; }

        public string Estado => Pagada ? "CONFIRMADO" : FechaExpiracionUtc <= DateTime.UtcNow ? "EXPIRADO" : "PENDIENTE";
    }

    /// <summary>Los pagos confirmados nunca se borran.</summary>
    public class PagoQR
    {
        public int IdPago { get; set; }
        public Guid Referencia { get; set; }
        public int IdSolicitud { get; set; }
        public SolicitudPagoQR? Solicitud { get; set; }
        public long IdCuentaOrigen { get; set; }
        public Cuenta? CuentaOrigen { get; set; }
        public long IdCuentaDestino { get; set; }
        public decimal Importe { get; set; }
        public DateTime FechaPagoUtc { get; set; }
        [StringLength(20)] public string Estado { get; set; } = "CONFIRMADO";
        [StringLength(100)] public string IdempotencyKey { get; set; } = "";
    }

    public class RespuestaTasa
    {
        public string De { get; set; } = "";
        public string A { get; set; } = "";
        public decimal Tasa { get; set; }
        public string Fecha { get; set; } = "";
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
    }
}
