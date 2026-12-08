using System.Runtime.Serialization;

namespace ec.edu.monster.modelos.utilidades
{
    [DataContract(Namespace = EspacioNombres.WS)]
    public class DatosComercio
    {
        [DataMember(Name = "codigo", Order = 1)]
        public string Codigo { get; set; } = string.Empty;
        [DataMember(Name = "nombre", Order = 2)]
        public string Nombre { get; set; } = string.Empty;
        [DataMember(Name = "categoria", Order = 3)]
        public string Categoria { get; set; } = string.Empty;
        [DataMember(Name = "cuenta", Order = 4)]
        public string Cuenta { get; set; } = string.Empty;
        [DataMember(Name = "moneda", Order = 5)]
        public string Moneda { get; set; } = string.Empty;
        /// <summary>Token del QR del comercio.</summary>
        [DataMember(Name = "token", Order = 6)]
        public string Token { get; set; } = string.Empty;
        /// <summary>Texto que va dentro del QR: EUREKABANK|PAY|token.</summary>
        [DataMember(Name = "contenido", Order = 7)]
        public string Contenido { get; set; } = string.Empty;
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class RespuestaComercios : Respuesta
    {
        [DataMember(Name = "comercios", Order = 1)]
        public List<DatosComercio> Comercios { get; set; } = new();
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class RespuestaComercio : Respuesta
    {
        [DataMember(Name = "comercio", Order = 1)]
        public DatosComercio? Comercio { get; set; }
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class SolicitudPagoQR
    {
        /// <summary>Contenido leido del QR (EUREKABANK|PAY|token) o solo el token.</summary>
        [DataMember(Name = "codigo", Order = 1)]
        public string? Codigo { get; set; }
        [DataMember(Name = "cuentaOrigen", Order = 2)]
        public string? CuentaOrigen { get; set; }
        [DataMember(Name = "claveOrigen", Order = 3)]
        public string? ClaveOrigen { get; set; }
        [DataMember(Name = "importe", Order = 4)]
        public decimal Importe { get; set; }
        /// <summary>Evita cobrar dos veces si la solicitud se reenvia.</summary>
        [DataMember(Name = "claveIdempotencia", Order = 5)]
        public string? ClaveIdempotencia { get; set; }
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class DatosPago
    {
        [DataMember(Name = "referencia", Order = 1)]
        public string Referencia { get; set; } = string.Empty;
        [DataMember(Name = "comercio", Order = 2)]
        public string Comercio { get; set; } = string.Empty;
        [DataMember(Name = "cuentaOrigen", Order = 3)]
        public string CuentaOrigen { get; set; } = string.Empty;
        [DataMember(Name = "cuentaDestino", Order = 4)]
        public string CuentaDestino { get; set; } = string.Empty;
        [DataMember(Name = "importe", Order = 5)]
        public decimal Importe { get; set; }
        [DataMember(Name = "moneda", Order = 6)]
        public string Moneda { get; set; } = string.Empty;
        [DataMember(Name = "fecha", Order = 7)]
        public string Fecha { get; set; } = string.Empty;
        [DataMember(Name = "estado", Order = 8)]
        public string Estado { get; set; } = string.Empty;
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class RespuestaPago : Respuesta
    {
        [DataMember(Name = "pago", Order = 1)]
        public DatosPago? Pago { get; set; }
        /// <summary>Saldo de la cuenta de origen despues del pago.</summary>
        [DataMember(Name = "saldo", Order = 2)]
        public decimal Saldo { get; set; }
        /// <summary>true si la solicitud ya se habia procesado (misma clave de idempotencia).</summary>
        [DataMember(Name = "repetido", Order = 3)]
        public bool Repetido { get; set; }
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class RespuestaPagos : Respuesta
    {
        [DataMember(Name = "pagos", Order = 1)]
        public List<DatosPago> Pagos { get; set; } = new();
    }

    [DataContract(Namespace = EspacioNombres.WS)]
    public class RespuestaImagen : Respuesta
    {
        [DataMember(Name = "imagen", Order = 1)]
        public byte[] Imagen { get; set; } = Array.Empty<byte>();
    }
}
