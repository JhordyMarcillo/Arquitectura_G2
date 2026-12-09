using ec.edu.monster.modelos;
using System.ServiceModel;

namespace ec.edu.monster.servicios
{
    /// <summary>
    /// Proxy del servicio SOAP EurekaBank con ChannelFactory (WCF). Expone la misma interfaz
    /// que el proxy REST, asi las vistas no cambian entre TI.
    /// </summary>
    public class ServicioEurekaBankSoap : IServicioEurekaBank
    {
        public const string URL_POR_DEFECTO = "http://localhost:5190/WSEurekaBank.svc";

        private string urlServidor = URL_POR_DEFECTO;
        private ChannelFactory<IWSEurekaBank>? fabrica;

        /// <summary>Si solo se escribe la IP (cambia segun la red) se arma la direccion completa.</summary>
        private static string CompletarUrl(string texto) =>
            texto.Length == 0 || texto.Contains('/') ? texto
            : new UriBuilder(URL_POR_DEFECTO) { Host = texto }.Uri.ToString();

        public string UrlServidor
        {
            get => urlServidor;
            set
            {
                urlServidor = CompletarUrl(value.Trim());
                fabrica?.Abort();
                fabrica = null;
            }
        }

        public RespuestaAutenticacion? Sesion { get; private set; }

        public async Task<RespuestaAutenticacion> IniciarSesionAsync(string usuario, string clave)
        {
            Sesion = null;
            SoapRespuestaSesion r = await LlamarAsync(canal => canal.IniciarSesionAsync(usuario, clave));
            Sesion = new RespuestaAutenticacion
            {
                Estado = r.Estado, Codigo = r.Codigo, Mensaje = r.Mensaje, Token = r.Token,
                Expiracion = r.Expiracion, CodigoEmpleado = r.CodigoEmpleado, NombreEmpleado = r.NombreEmpleado
            };
            return Sesion;
        }

        public void CerrarSesion() => Sesion = null;

        public void RestaurarSesion(RespuestaAutenticacion sesion) => Sesion = sesion;

        public async Task<RespuestaCuentas> ListarCuentasAsync()
        {
            SoapRespuestaCuentas r = await LlamarAsync(canal => canal.ListarCuentasAsync(Token));
            return new RespuestaCuentas
            {
                Estado = r.Estado, Codigo = r.Codigo, Mensaje = r.Mensaje,
                Cuentas = r.Cuentas.Select(c => new DatosCuenta
                {
                    Codigo = c.Codigo, Cliente = c.Cliente, Moneda = c.Moneda, Saldo = c.Saldo, Estado = c.Estado
                }).ToList()
            };
        }

        public async Task<RespuestaMovimientos> ConsultarMovimientosAsync(string cuenta)
        {
            SoapRespuestaMovimientos r = await LlamarAsync(canal => canal.ConsultarMovimientosAsync(Token, cuenta.Trim()));
            return new RespuestaMovimientos
            {
                Estado = r.Estado, Codigo = r.Codigo, Mensaje = r.Mensaje, Cuenta = r.Cuenta, Moneda = r.Moneda, Saldo = r.Saldo,
                Movimientos = r.Movimientos.Select(m => new DatosMovimiento
                {
                    Numero = m.Numero, Fecha = m.Fecha, Tipo = m.Tipo, Descripcion = m.Descripcion,
                    Accion = m.Accion, Importe = m.Importe, CuentaReferencia = m.CuentaReferencia
                }).ToList()
            };
        }

        public Task<RespuestaOperacion> DepositarAsync(string cuenta, decimal importe) =>
                OperarAsync(canal => canal.RegistrarDepositoAsync(Token, cuenta, importe));

        public Task<RespuestaOperacion> RetirarAsync(string cuenta, string clave, decimal importe) =>
                OperarAsync(canal => canal.RegistrarRetiroAsync(Token, cuenta, clave, importe));

        public Task<RespuestaOperacion> TransferirAsync(string cuentaOrigen, string claveOrigen, string cuentaDestino, decimal importe) =>
                OperarAsync(canal => canal.RegistrarTransferenciaAsync(Token, cuentaOrigen, claveOrigen, cuentaDestino, importe));

        // ------------------------------------------------------------------ funciones del Mashup

        public async Task<RespuestaMonedas> ListarMonedasAsync() =>
                Convertido<RespuestaMonedas>(await LlamarAsync(canal => canal.ListarMonedasAsync(Token)));

        public async Task<RespuestaConversion> ConvertirAsync(string de, string a, decimal monto) =>
                Convertido<RespuestaConversion>(await LlamarAsync(canal => canal.ConvertirAsync(Token, de, a, monto)));

        public async Task<RespuestaConversion> ConvertirSaldoAsync(string cuenta, string a) =>
                Convertido<RespuestaConversion>(await LlamarAsync(canal => canal.ConvertirSaldoAsync(Token, cuenta.Trim(), a)));

        public async Task<RespuestaComercios> ListarComerciosAsync() =>
                Convertido<RespuestaComercios>(await LlamarAsync(canal => canal.ListarComerciosAsync(Token)));

        public async Task<RespuestaComercio> IdentificarQrAsync(string codigo) =>
                Convertido<RespuestaComercio>(await LlamarAsync(canal => canal.IdentificarQrAsync(Token, codigo.Trim())));

        public async Task<RespuestaPago> PagarConQrAsync(string codigo, string cuentaOrigen, string claveOrigen, decimal importe, string claveIdempotencia) =>
                Convertido<RespuestaPago>(await LlamarAsync(canal => canal.PagarConQrAsync(Token, codigo, cuentaOrigen, claveOrigen, importe, claveIdempotencia)));

        public async Task<RespuestaPagos> ListarPagosAsync(string? cuenta) =>
                Convertido<RespuestaPagos>(await LlamarAsync(canal => canal.ListarPagosAsync(Token, cuenta?.Trim() ?? string.Empty)));

        public async Task<RespuestaPago> ConsultarPagoAsync(string referencia) =>
                Convertido<RespuestaPago>(await LlamarAsync(canal => canal.ConsultarPagoAsync(Token, referencia.Trim())));

        public async Task<RespuestaAgencias> ListarAgenciasAsync() =>
                Convertido<RespuestaAgencias>(await LlamarAsync(canal => canal.ListarAgenciasAsync(Token)));

        public async Task<RespuestaRutas> ObtenerRutasAsync(string codigoAgencia, double latitud, double longitud) =>
                Convertido<RespuestaRutas>(await LlamarAsync(canal => canal.ObtenerRutasAsync(Token, codigoAgencia.Trim(), latitud, longitud)));

        public async Task<byte[]> ObtenerImagenQrAsync(string codigo) =>
                (await LlamarAsync(canal => canal.ObtenerImagenQrAsync(Token, codigo.Trim()))).Imagen;

        /// <summary>El mensaje SOAP y el modelo de las vistas tienen las mismas propiedades.</summary>
        private static T Convertido<T>(object mensaje) =>
                System.Text.Json.JsonSerializer.Deserialize<T>(System.Text.Json.JsonSerializer.Serialize(mensaje, mensaje.GetType()))!;

        // ------------------------------------------------------------------ comunicacion

        private string Token => Sesion?.Token ?? string.Empty;

        private async Task<RespuestaOperacion> OperarAsync(Func<IWSEurekaBank, Task<SoapRespuestaOperacion>> llamada)
        {
            SoapRespuestaOperacion r = await LlamarAsync(llamada);
            return new RespuestaOperacion { Estado = r.Estado, Codigo = r.Codigo, Mensaje = r.Mensaje, Cuenta = r.Cuenta, Saldo = r.Saldo };
        }

        /// <summary>Invoca la operacion y convierte estado ERROR o fallas de red en ExcepcionServicio.</summary>
        private async Task<T> LlamarAsync<T>(Func<IWSEurekaBank, Task<T>> llamada) where T : SoapRespuesta
        {
            T respuesta;
            IWSEurekaBank canal;
            try
            {
                canal = Fabrica().CreateChannel();
            }
            catch (Exception e) when (e is UriFormatException or ArgumentException)
            {
                throw new ExcepcionServicio(ExcepcionServicio.SIN_CONEXION, "La URL del servidor no es valida: " + UrlServidor, e);
            }

            try
            {
                respuesta = await llamada(canal);
                ((ICommunicationObject)canal).Close();
            }
            catch (Exception e) when (e is CommunicationException or TimeoutException)
            {
                ((ICommunicationObject)canal).Abort();
                throw new ExcepcionServicio(ExcepcionServicio.SIN_CONEXION,
                        "No se pudo conectar con el servidor " + UrlServidor, e);
            }

            if (respuesta is null || respuesta.Estado != "OK")
            {
                if (respuesta?.Codigo is "AUTH-001" or "AUTH-002")
                {
                    Sesion = null;
                }
                throw new ExcepcionServicio(respuesta?.Codigo ?? "SRV-001", respuesta?.Mensaje ?? "Respuesta vacia del servidor");
            }
            return respuesta;
        }

        private ChannelFactory<IWSEurekaBank> Fabrica()
        {
            if (fabrica is null)
            {
                BasicHttpBinding enlace = new()
                {
                    MaxReceivedMessageSize = 4 * 1024 * 1024,
                    SendTimeout = TimeSpan.FromSeconds(60),
                    ReceiveTimeout = TimeSpan.FromSeconds(60),
                    OpenTimeout = TimeSpan.FromSeconds(60)
                };
                fabrica = new ChannelFactory<IWSEurekaBank>(enlace, new EndpointAddress(UrlServidor));
            }
            return fabrica;
        }
    }
}
