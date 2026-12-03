using ec.edu.monster.datos;
using ec.edu.monster.integracion;
using ec.edu.monster.modelos.utilidades;

namespace ec.edu.monster.servicios
{
    /// <summary>Conversion de monedas con la API Frankfurter (importes y saldos de cuentas).</summary>
    public class ServicioConversion
    {
        private readonly ClienteFrankfurter frankfurter;
        private readonly RepositorioCuenta repositorioCuenta = new();

        public ServicioConversion() : this(new ClienteFrankfurter())
        {
        }

        internal ServicioConversion(ClienteFrankfurter frankfurter)
        {
            this.frankfurter = frankfurter;
        }

        public RespuestaMonedas Monedas()
        {
            RespuestaMonedas respuesta = Respuesta.Exito<RespuestaMonedas>("Monedas disponibles");
            respuesta.Monedas = ClienteFrankfurter.MONEDAS.ToList();
            return respuesta;
        }

        public RespuestaTasa Tasa(string? de, string? a)
        {
            RespuestaTasa tasa = frankfurter.ObtenerTasa(de ?? string.Empty, a ?? string.Empty);
            return new RespuestaTasa
            {
                Estado = CodigosRespuesta.ESTADO_OK, Codigo = CodigosRespuesta.EXITO, Mensaje = "Tasa consultada correctamente",
                De = tasa.De, A = tasa.A, Tasa = tasa.Tasa, Fecha = tasa.Fecha
            };
        }

        public RespuestaConversion Convertir(SolicitudConversion solicitud)
        {
            ServicioOperaciones.ValidarImporte(solicitud.Monto);
            return Calcular(solicitud.De, solicitud.A, solicitud.Monto, null);
        }

        /// <summary>Convierte el saldo de una cuenta a otra moneda (01 = Soles/PEN, 02 = Dolares/USD).</summary>
        public RespuestaConversion ConvertirSaldo(string cuenta, string? a)
        {
            CuentaInterna datos = repositorioCuenta.Buscar(cuenta.Trim())
                    ?? throw new ExcepcionNegocio(CodigosRespuesta.CUENTA_NO_EXISTE, "La cuenta " + cuenta + " no existe",
                            StatusCodes.Status404NotFound);
            string moneda = datos.CodigoMoneda == "01" ? "PEN" : "USD";
            return Calcular(moneda, a, datos.Saldo, datos.Codigo);
        }

        private RespuestaConversion Calcular(string? de, string? a, decimal monto, string? cuenta)
        {
            RespuestaTasa tasa = frankfurter.ObtenerTasa(de ?? string.Empty, a ?? string.Empty);
            RespuestaConversion respuesta = Respuesta.Exito<RespuestaConversion>("Conversion realizada correctamente");
            respuesta.De = tasa.De;
            respuesta.A = tasa.A;
            respuesta.Monto = monto;
            respuesta.Tasa = tasa.Tasa;
            respuesta.Resultado = decimal.Round(monto * tasa.Tasa, 2);
            respuesta.Fecha = tasa.Fecha;
            respuesta.Cuenta = cuenta;
            return respuesta;
        }
    }
}
