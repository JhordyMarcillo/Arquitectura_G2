namespace ec.edu.monster.modelos.utilidades
{
    public class DatosComercio
    {
        public string Codigo { get; set; } = string.Empty;
        public string Nombre { get; set; } = string.Empty;
        public string Categoria { get; set; } = string.Empty;
        public string Cuenta { get; set; } = string.Empty;
        public string Moneda { get; set; } = string.Empty;
        /// <summary>Token del QR del comercio.</summary>
        public string Token { get; set; } = string.Empty;
        /// <summary>Texto que va dentro del QR: EUREKABANK|PAY|token.</summary>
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

    public class SolicitudPagoQR
    {
        /// <summary>Contenido leido del QR (EUREKABANK|PAY|token) o solo el token.</summary>
        public string? Codigo { get; set; }
        public string? CuentaOrigen { get; set; }
        public string? ClaveOrigen { get; set; }
        public decimal Importe { get; set; }
        /// <summary>Evita cobrar dos veces si la solicitud se reenvia.</summary>
        public string? ClaveIdempotencia { get; set; }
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
    }

    public class RespuestaPago : Respuesta
    {
        public DatosPago? Pago { get; set; }
        /// <summary>Saldo de la cuenta de origen despues del pago.</summary>
        public decimal Saldo { get; set; }
        /// <summary>true si la solicitud ya se habia procesado (misma clave de idempotencia).</summary>
        public bool Repetido { get; set; }
    }

    public class RespuestaPagos : Respuesta
    {
        public List<DatosPago> Pagos { get; set; } = new();
    }
}
