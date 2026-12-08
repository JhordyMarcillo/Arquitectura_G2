using EurekaBank.Data;
using EurekaBank.Models;
using Microsoft.EntityFrameworkCore;

namespace EurekaBank.Services
{
    /// <summary>
    /// Depositos y retiros. El saldo se actualiza en una sola sentencia con su condicion,
    /// dentro de una transaccion: dos retiros a la vez no pueden dejarlo en negativo.
    /// </summary>
    public class ServicioBanco(EurekaBankContext bd)
    {
        public async Task<Movimiento> RegistrarAsync(long idCuenta, string tipo, decimal valor, string? descripcion)
        {
            Operacion operacion = Operacion.Crear(tipo);
            ValidarImporte(valor);

            await using var transaccion = await bd.Database.BeginTransactionAsync();
            Movimiento movimiento = await AplicarAsync(bd, idCuenta, operacion.Efecto(valor), operacion.Tipo, descripcion);
            await bd.SaveChangesAsync();
            await transaccion.CommitAsync();
            return movimiento;
        }

        public static void ValidarImporte(decimal valor)
        {
            if (valor <= 0 || valor > 1_000_000 || decimal.Round(valor, 2) != valor)
            {
                throw new ExcepcionNegocio("El importe debe ser mayor que cero y con maximo dos decimales");
            }
        }

        /// <summary>Suma (o resta) a una cuenta activa y deja el movimiento listo para guardar.</summary>
        public static async Task<Movimiento> AplicarAsync(EurekaBankContext bd, long idCuenta, decimal efecto, string tipo, string? descripcion)
        {
            int filas = await bd.Cuentas
                    .Where(c => c.IdCuenta == idCuenta && c.Estado == "ACTIVA" && c.Saldo + efecto >= 0)
                    .ExecuteUpdateAsync(s => s.SetProperty(c => c.Saldo, c => c.Saldo + efecto));
            if (filas == 0)
            {
                throw new ExcepcionNegocio("Saldo insuficiente o cuenta inactiva");
            }
            Movimiento movimiento = new()
            {
                IdCuenta = idCuenta,
                Tipo = tipo,
                Valor = Math.Abs(efecto),
                Fecha = DateTime.Now,
                Descripcion = descripcion,
                SaldoResultante = await bd.Cuentas.Where(c => c.IdCuenta == idCuenta).Select(c => c.Saldo).SingleAsync()
            };
            bd.Movimientos.Add(movimiento);
            return movimiento;
        }
    }
}
