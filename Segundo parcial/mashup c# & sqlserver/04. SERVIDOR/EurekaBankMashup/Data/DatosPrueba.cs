using EurekaBank.Models;
using Microsoft.EntityFrameworkCore;

namespace EurekaBank.Data
{
    /// <summary>Datos de prueba; solo se insertan si la base esta vacia.</summary>
    public static class DatosPrueba
    {
        public static void Cargar(EurekaBankContext bd)
        {
            if (bd.Usuarios.Any())
            {
                return;
            }

            Cliente Persona(string identificacion, string nombre, string apellido, string correo, string? usuario = null, string? clave = null, string rol = Usuario.CLIENTE) => new()
            {
                Identificacion = identificacion,
                Nombre = nombre,
                Apellido = apellido,
                Correo = correo,
                Telefono = "0991234567",
                Usuario = usuario is null ? null : new Usuario { Username = usuario, PasswordHash = BCrypt.Net.BCrypt.HashPassword(clave), Rol = rol }
            };

            Cuenta Cuenta(Cliente dueno, string numero, string tipo, decimal saldo)
            {
                Cuenta cuenta = new() { Cliente = dueno, NumeroCuenta = numero, Tipo = tipo };
                cuenta.SaldoInicial(saldo);
                if (saldo > 0)
                {
                    cuenta.Movimientos.Add(new Movimiento { Tipo = "DEPOSITO", Valor = saldo, Fecha = DateTime.Now, Descripcion = "Deposito inicial de prueba", SaldoResultante = saldo });
                }
                bd.Cuentas.Add(cuenta);
                return cuenta;
            }

            bd.Clientes.Add(Persona("1700000001", "Monster", "Administrador", "monster@eurekabank.com", "MONSTER", "Monster9", Usuario.ADMIN));
            Cliente juan = Persona("1712345678", "Juan", "Perez", "juan@eurekabank.com", "jperez", "Cliente123");
            Cuenta(juan, "22000012345", "AHORROS", 2500m);
            Cuenta(juan, "22000012346", "CORRIENTE", 400m);

            (string Ruc, string Nombre, string Cuenta, string Direccion)[] comercios =
            {
                ("1790000001001", "Supermercado Los Andes", "99000001", "Av. Amazonas N36-120, Quito"),
                ("1790000002001", "Supermercado TuMonster", "99000002", "Av. General Enriquez 800, Sangolqui")
            };
            foreach (var c in comercios)
            {
                Cliente dueno = Persona(c.Ruc, c.Nombre, "S.A.", $"{c.Cuenta}@comercio.ec");
                bd.Establecimientos.Add(new Establecimiento
                {
                    NombreComercial = c.Nombre,
                    IdentificacionTributaria = c.Ruc,
                    Direccion = c.Direccion,
                    Correo = dueno.Correo,
                    CuentaReceptora = Cuenta(dueno, c.Cuenta, "CORRIENTE", 0m)
                });
            }

            Agencia Nueva(string codigo, string nombre, string direccion, double lat, double lon, bool activa = true) => new()
            {
                Codigo = codigo, Nombre = "Agencia EurekaBank " + nombre, Direccion = direccion, Ciudad = "Quito", Provincia = "Pichincha",
                Telefono = "022345678", Correo = nombre.ToLower() + "@eurekabank.com", Latitud = lat, Longitud = lon, Activa = activa,
                Horario = "Lunes a viernes 09:00-17:00", Servicios = "Cajeros, depositos, retiros"
            };
            bd.Agencias.AddRange(
                Nueva("AGE001", "Centro", "Centro de Quito", -0.220164, -78.512327),
                Nueva("AGE002", "Norte", "Sector norte de Quito", -0.151820, -78.484120),
                Nueva("AGE003", "Valle", "Valle de Los Chillos", -0.292000, -78.459000),
                Nueva("AGE004", "Sur", "Sector Quitumbe", -0.295000, -78.556000),
                Nueva("AGE005", "Cumbaya", "Parroquia Cumbaya", -0.200000, -78.431000),
                Nueva("AGE006", "Sangolqui", "Centro de Sangolqui", -0.331000, -78.447000, activa: false));
            bd.SaveChanges();
        }
    }
}
