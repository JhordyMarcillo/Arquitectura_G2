using System.Net;
using System.Net.NetworkInformation;
using System.Net.Sockets;
using System.Security.Cryptography;
using EurekaBank.Data;
using EurekaBank.Models;
using Microsoft.EntityFrameworkCore;
using QRCoder;

namespace EurekaBank.Services
{
    public class ServicioPagosQR(EurekaBankContext bd)
    {
        public static readonly TimeSpan VIGENCIA = TimeSpan.FromMinutes(10);

        public async Task<SolicitudPagoQR> CrearSolicitudAsync(int idEstablecimiento, decimal importe)
        {
            ServicioBanco.ValidarImporte(importe);
            if (!await bd.Establecimientos.AnyAsync(e => e.IdEstablecimiento == idEstablecimiento && e.Activo))
            {
                throw new ExcepcionNegocio("El establecimiento no existe o esta inactivo");
            }
            SolicitudPagoQR solicitud = new()
            {
                Token = Convert.ToHexString(RandomNumberGenerator.GetBytes(24)),     // aleatorio, sin datos sensibles
                IdEstablecimiento = idEstablecimiento,
                Importe = importe,
                FechaCreacionUtc = DateTime.UtcNow,
                FechaExpiracionUtc = DateTime.UtcNow.Add(VIGENCIA)
            };
            bd.SolicitudesPagoQR.Add(solicitud);
            await bd.SaveChangesAsync();
            return solicitud;
        }

        public Task<SolicitudPagoQR?> BuscarAsync(string token) =>
            bd.SolicitudesPagoQR.AsNoTracking().Include(s => s.Establecimiento).SingleOrDefaultAsync(s => s.Token == token);

        /// <summary>Debito, credito, movimientos y pago en una sola transaccion: o se hace todo o nada.</summary>
        public async Task<PagoQR> PagarAsync(string token, long idCuenta, long idCliente, string idempotencia)
        {
            PagoQR? repetido = await bd.PagosQR.AsNoTracking().SingleOrDefaultAsync(p => p.IdempotencyKey == idempotencia);
            if (repetido is not null)
            {
                // el mismo envio dos veces devuelve el mismo comprobante, y solo a su dueno
                return await bd.Cuentas.AnyAsync(c => c.IdCuenta == repetido.IdCuentaOrigen && c.IdCliente == idCliente)
                        ? repetido : throw new ExcepcionNegocio("Solicitud de pago no valida");
            }

            SolicitudPagoQR solicitud = await BuscarAsync(token) ?? throw new ExcepcionNegocio("El codigo QR no existe");
            Establecimiento comercio = solicitud.Establecimiento!;
            if (!comercio.Activo)
            {
                throw new ExcepcionNegocio("El establecimiento esta inactivo");
            }
            if (!await bd.Cuentas.AnyAsync(c => c.IdCuenta == idCuenta && c.IdCliente == idCliente))
            {
                throw new ExcepcionNegocio("Solo puede pagar desde sus propias cuentas");
            }
            if (idCuenta == comercio.IdCuentaReceptora)
            {
                throw new ExcepcionNegocio("La cuenta de origen es la misma del comercio");
            }

            await using var transaccion = await bd.Database.BeginTransactionAsync();
            // se marca primero: si dos pagos llegan a la vez, solo uno encuentra la solicitud libre
            DateTime ahora = DateTime.UtcNow;
            int libre = await bd.SolicitudesPagoQR
                    .Where(s => s.IdSolicitud == solicitud.IdSolicitud && !s.Pagada && s.FechaExpiracionUtc > ahora)
                    .ExecuteUpdateAsync(s => s.SetProperty(x => x.Pagada, true));
            if (libre == 0)
            {
                throw new ExcepcionNegocio("Este QR ya fue pagado o esta vencido");
            }

            await ServicioBanco.AplicarAsync(bd, idCuenta, -solicitud.Importe, "PAGO_QR", "Pago QR a " + comercio.NombreComercial);
            await ServicioBanco.AplicarAsync(bd, comercio.IdCuentaReceptora, solicitud.Importe, "COBRO_QR", "Cobro QR");
            PagoQR pago = new()
            {
                Referencia = Guid.NewGuid(),
                IdSolicitud = solicitud.IdSolicitud,
                IdCuentaOrigen = idCuenta,
                IdCuentaDestino = comercio.IdCuentaReceptora,
                Importe = solicitud.Importe,
                FechaPagoUtc = ahora,
                IdempotencyKey = idempotencia
            };
            bd.PagosQR.Add(pago);
            await bd.SaveChangesAsync();
            await transaccion.CommitAsync();
            return pago;
        }

        public static string ImagenBase64(string texto)
        {
            using QRCodeData datos = QRCodeGenerator.GenerateQrCode(texto, QRCodeGenerator.ECCLevel.Q);
            using PngByteQRCode png = new(datos);
            return Convert.ToBase64String(png.GetGraphic(8));
        }

        /// <summary>Un QR con "localhost" no sirve en el celular: se cambia por la IP de red de la PC.</summary>
        public static string DireccionParaCelular(HttpRequest peticion, string ruta)
        {
            string host = peticion.Host.Host;
            if (host is "localhost" or "127.0.0.1")
            {
                host = NetworkInterface.GetAllNetworkInterfaces()
                        .Where(n => n.OperationalStatus == OperationalStatus.Up && n.GetIPProperties().GatewayAddresses.Count > 0)
                        .SelectMany(n => n.GetIPProperties().UnicastAddresses)
                        .Select(a => a.Address)
                        .FirstOrDefault(a => a.AddressFamily == AddressFamily.InterNetwork && !IPAddress.IsLoopback(a))?.ToString() ?? host;
            }
            string puerto = peticion.Host.Port is int p ? ":" + p : "";
            return $"{peticion.Scheme}://{host}{puerto}{ruta}";
        }
    }
}
