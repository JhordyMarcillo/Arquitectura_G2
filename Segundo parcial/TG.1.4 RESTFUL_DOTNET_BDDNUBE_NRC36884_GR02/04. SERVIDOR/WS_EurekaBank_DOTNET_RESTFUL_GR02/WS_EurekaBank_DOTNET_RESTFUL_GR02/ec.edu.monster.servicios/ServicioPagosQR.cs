using ec.edu.monster.datos;
using ec.edu.monster.modelos.utilidades;
using ec.edu.monster.modelos.utilidades.enums;
using ec.edu.monster.modelos.utilidades.mapeadores;
using Microsoft.Data.SqlClient;
using QRCoder;
using System.Globalization;

namespace ec.edu.monster.servicios
{
    /// <summary>
    /// Pagos con QR: el QR identifica al comercio; el pago descuenta de una cuenta del cliente (mas el costo
    /// por movimiento) y acredita la cuenta del comercio, todo en una transaccion.
    /// </summary>
    public class ServicioPagosQR
    {
        private static readonly Random AZAR = new();
        private const decimal MAXIMO = 10000m;

        private readonly RepositorioPagoQR repositorio = new();
        private readonly RepositorioCuenta repositorioCuenta = new();
        private readonly RepositorioMovimiento repositorioMovimiento = new();

        public RespuestaComercios ListarComercios()
        {
            RespuestaComercios respuesta = Respuesta.Exito<RespuestaComercios>("Comercios consultados correctamente");
            respuesta.Comercios = repositorio.ListarComercios();
            return respuesta;
        }

        public RespuestaComercio Identificar(string? codigo)
        {
            DatosComercio comercio = repositorio.BuscarPorToken(ExtraerToken(codigo))?.Comercio
                    ?? throw new ExcepcionNegocio(CodigosRespuesta.COMERCIO_NO_EXISTE, "El codigo QR no pertenece a ningun comercio activo",
                            StatusCodes.Status404NotFound);
            RespuestaComercio respuesta = Respuesta.Exito<RespuestaComercio>("Comercio identificado");
            respuesta.Comercio = comercio;
            return respuesta;
        }

        public byte[] ImagenQr(string? codigo, int tamano = 8)
        {
            string token = ExtraerToken(codigo);
            if (repositorio.BuscarPorToken(token) is null)
            {
                throw new ExcepcionNegocio(CodigosRespuesta.COMERCIO_NO_EXISTE, "El codigo QR no pertenece a ningun comercio activo",
                        StatusCodes.Status404NotFound);
            }
            using QRCodeGenerator generador = new();
            using QRCodeData datos = generador.CreateQrCode(RepositorioPagoQR.PREFIJO_QR + token, QRCodeGenerator.ECCLevel.M);
            return new PngByteQRCode(datos).GetGraphic(Math.Clamp(tamano, 2, 20));
        }

        public RespuestaPago Pagar(SolicitudPagoQR solicitud, string codigoEmpleado)
        {
            string token = ExtraerToken(solicitud.Codigo);
            string origen = ServicioOperaciones.Requerido(solicitud.CuentaOrigen, "La cuenta de origen es obligatoria");
            string clave = ServicioOperaciones.Requerido(solicitud.ClaveOrigen, "La clave de la cuenta de origen es obligatoria");
            string idem = ServicioOperaciones.Requerido(solicitud.ClaveIdempotencia, "La clave de idempotencia es obligatoria");
            if (idem.Length > 60)
            {
                throw new ExcepcionNegocio(CodigosRespuesta.DATOS_INCONSISTENTES, "La clave de idempotencia admite maximo 60 caracteres");
            }
            ServicioOperaciones.ValidarImporte(solicitud.Importe);
            if (solicitud.Importe > MAXIMO)
            {
                throw new ExcepcionNegocio(CodigosRespuesta.DATOS_INCONSISTENTES, "El pago maximo por operacion es " + MAXIMO.ToString("0.00", CultureInfo.InvariantCulture));
            }

            using SqlConnection conexion = AccesoDB.ObtenerConexion();
            using SqlTransaction transaccion = conexion.BeginTransaction();
            try
            {
                // Misma clave = misma solicitud reenviada: se devuelve el pago anterior sin cobrar otra vez
                if (repositorio.Existe(conexion, transaccion, idem, out string existente))
                {
                    transaccion.Commit();
                    return ArmarRespuesta(repositorio.BuscarPago(existente)!, null, true);
                }

                (DatosComercio Comercio, int IdQr) encontrado = repositorio.BuscarPorToken(conexion, transaccion, token)
                        ?? throw new ExcepcionNegocio(CodigosRespuesta.COMERCIO_NO_EXISTE, "El codigo QR no pertenece a ningun comercio activo",
                                StatusCodes.Status404NotFound);
                string destino = encontrado.Comercio.Cuenta;
                if (origen == destino)
                {
                    throw new ExcepcionNegocio(CodigosRespuesta.MISMA_CUENTA, "La cuenta de origen es la cuenta del comercio");
                }

                // Se bloquean en orden de codigo para evitar interbloqueos
                bool origenPrimero = string.CompareOrdinal(origen, destino) < 0;
                CuentaInterna primera = CuentaActiva(conexion, transaccion, origenPrimero ? origen : destino);
                CuentaInterna segunda = CuentaActiva(conexion, transaccion, origenPrimero ? destino : origen);
                CuentaInterna cuentaOrigen = origenPrimero ? primera : segunda;
                CuentaInterna cuentaDestino = origenPrimero ? segunda : primera;

                ServicioOperaciones.ValidarClave(cuentaOrigen, clave);
                if (cuentaOrigen.CodigoMoneda != cuentaDestino.CodigoMoneda)
                {
                    throw new ExcepcionNegocio(CodigosRespuesta.MONEDAS_DISTINTAS,
                            "El comercio cobra en " + cuentaDestino.Moneda + " y la cuenta " + origen + " es en " + cuentaOrigen.Moneda
                            + ". Pague con una cuenta en " + cuentaDestino.Moneda, StatusCodes.Status409Conflict);
                }
                ServicioOperaciones.ValidarSaldo(cuentaOrigen, solicitud.Importe);

                cuentaOrigen.Saldo -= solicitud.Importe + cuentaOrigen.CostoMovimiento;
                Movimiento(conexion, transaccion, cuentaOrigen, codigoEmpleado, TipoMovimiento.PAGO_QR_SALIDA, solicitud.Importe, destino);
                Movimiento(conexion, transaccion, cuentaOrigen, codigoEmpleado, TipoMovimiento.COSTO_MOVIMIENTO, cuentaOrigen.CostoMovimiento, null);
                repositorioCuenta.Actualizar(conexion, transaccion, cuentaOrigen);

                cuentaDestino.Saldo += solicitud.Importe;
                Movimiento(conexion, transaccion, cuentaDestino, codigoEmpleado, TipoMovimiento.PAGO_QR_ENTRADA, solicitud.Importe, origen);
                repositorioCuenta.Actualizar(conexion, transaccion, cuentaDestino);

                string referencia = "PQR-" + DateTime.Now.ToString("yyyyMMddHHmmss", CultureInfo.InvariantCulture) + "-" + AZAR.Next(1000, 10000);
                repositorio.Insertar(conexion, transaccion, referencia, encontrado.IdQr, origen, destino, solicitud.Importe, codigoEmpleado, idem);
                transaccion.Commit();

                return ArmarRespuesta(repositorio.BuscarPago(referencia)!, cuentaOrigen.Saldo, false);
            }
            catch
            {
                transaccion.Rollback();
                throw;
            }
        }

        public RespuestaPagos Historial(string? cuenta)
        {
            RespuestaPagos respuesta = Respuesta.Exito<RespuestaPagos>("Pagos consultados correctamente");
            respuesta.Pagos = repositorio.Listar(cuenta);
            return respuesta;
        }

        public RespuestaPago Comprobante(string referencia)
        {
            DatosPago pago = repositorio.BuscarPago(referencia.Trim())
                    ?? throw new ExcepcionNegocio(CodigosRespuesta.PAGO_NO_EXISTE, "El pago " + referencia + " no existe",
                            StatusCodes.Status404NotFound);
            return ArmarRespuesta(pago, null, false);
        }

        /// <summary>Acepta el contenido del QR (EUREKABANK|PAY|token) o el token solo.</summary>
        internal static string ExtraerToken(string? codigo)
        {
            string texto = (codigo ?? string.Empty).Trim();
            if (texto.StartsWith(RepositorioPagoQR.PREFIJO_QR, StringComparison.Ordinal))
            {
                texto = texto[RepositorioPagoQR.PREFIJO_QR.Length..];
            }
            if (!Guid.TryParse(texto, out Guid token))
            {
                throw new ExcepcionNegocio(CodigosRespuesta.QR_INVALIDO, "El codigo QR no tiene un formato valido");
            }
            return token.ToString().ToLowerInvariant();
        }

        private CuentaInterna CuentaActiva(SqlConnection conexion, SqlTransaction transaccion, string codigo)
        {
            CuentaInterna cuenta = repositorioCuenta.BuscarParaActualizar(conexion, transaccion, codigo)
                    ?? throw new ExcepcionNegocio(CodigosRespuesta.CUENTA_NO_EXISTE, "La cuenta " + codigo + " no existe",
                            StatusCodes.Status404NotFound);
            if (cuenta.Estado != EstadoCuenta.ACTIVO)
            {
                throw new ExcepcionNegocio(CodigosRespuesta.CUENTA_NO_ACTIVA,
                        "La cuenta " + codigo + " no esta activa (" + cuenta.Estado + ")", StatusCodes.Status409Conflict);
            }
            return cuenta;
        }

        private void Movimiento(SqlConnection conexion, SqlTransaction transaccion, CuentaInterna cuenta, string empleado,
                TipoMovimiento tipo, decimal importe, string? referencia)
        {
            cuenta.ContadorMovimientos++;
            repositorioMovimiento.Insertar(conexion, transaccion, cuenta.Codigo, cuenta.ContadorMovimientos, empleado,
                    TipoMovimientoMapper.ACodigo(tipo), importe, referencia);
        }

        private static RespuestaPago ArmarRespuesta(DatosPago pago, decimal? saldo, bool repetido)
        {
            RespuestaPago respuesta = Respuesta.Exito<RespuestaPago>(
                    repetido ? "El pago ya se habia procesado" : "Pago realizado correctamente");
            respuesta.Pago = pago;
            respuesta.Saldo = decimal.Round(saldo ?? 0m, 2);
            respuesta.Repetido = repetido;
            return respuesta;
        }
    }
}
