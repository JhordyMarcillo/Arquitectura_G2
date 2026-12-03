using ec.edu.monster.modelos.utilidades;
using Microsoft.Data.SqlClient;
using System.Globalization;

namespace ec.edu.monster.datos
{
    public class RepositorioPagoQR
    {
        public const string PREFIJO_QR = "EUREKABANK|PAY|";

        // Uniones simples (sin hash ni ordenamiento en SQL Server): evitan esperar una concesion de memoria
        // en instancias pequenas de RDS; el orden se aplica en C#.
        private const string SIN_MEMORIA = " OPTION (LOOP JOIN)";

        private const string SQL_COMERCIOS = @"
            SELECT c.chr_comecodigo, c.vch_comenombre, ISNULL(c.vch_comecategoria, ''), c.chr_cuencodigo,
                   m.vch_monedescripcion, q.chr_qrtoken, q.int_qrcodigo
            FROM Comercio c
            JOIN CodigoQR q ON q.chr_comecodigo = c.chr_comecodigo AND q.vch_qrestado = 'ACTIVO'
            JOIN Cuenta cu ON cu.chr_cuencodigo = c.chr_cuencodigo
            JOIN Moneda m ON m.chr_monecodigo = cu.chr_monecodigo
            WHERE c.vch_comeestado = 'ACTIVO'";

        private const string SQL_PAGOS = @"
            SELECT p.vch_pagoreferencia, c.vch_comenombre, p.chr_cuenorigen, p.chr_cuendestino, p.dec_pagoimporte,
                   m.vch_monedescripcion, p.dtt_pagofecha, p.vch_pagoestado
            FROM PagoQR p
            JOIN CodigoQR q ON q.int_qrcodigo = p.int_qrcodigo
            JOIN Comercio c ON c.chr_comecodigo = q.chr_comecodigo
            JOIN Cuenta co ON co.chr_cuencodigo = p.chr_cuenorigen
            JOIN Moneda m ON m.chr_monecodigo = co.chr_monecodigo";

        public List<DatosComercio> ListarComercios()
        {
            using SqlConnection conexion = AccesoDB.ObtenerConexion();
            using SqlCommand comando = new(SQL_COMERCIOS + SIN_MEMORIA, conexion);
            using SqlDataReader lector = comando.ExecuteReader();
            List<DatosComercio> lista = new();
            while (lector.Read())
            {
                lista.Add(LeerComercio(lector));
            }
            return lista.OrderBy(c => c.Codigo, StringComparer.Ordinal).ToList();
        }

        /// <summary>Busca el comercio dueno del token del QR (solo QR y comercios activos). Devuelve tambien el id del QR.</summary>
        public (DatosComercio Comercio, int IdQr)? BuscarPorToken(SqlConnection conexion, SqlTransaction? transaccion, string token)
        {
            using SqlCommand comando = new(SQL_COMERCIOS + " AND q.chr_qrtoken = @token" + SIN_MEMORIA, conexion, transaccion);
            comando.Parameters.AddWithValue("@token", token);
            using SqlDataReader lector = comando.ExecuteReader();
            return lector.Read() ? (LeerComercio(lector), lector.GetInt32(6)) : null;
        }

        public (DatosComercio Comercio, int IdQr)? BuscarPorToken(string token)
        {
            using SqlConnection conexion = AccesoDB.ObtenerConexion();
            return BuscarPorToken(conexion, null, token);
        }

        public bool Existe(SqlConnection conexion, SqlTransaction transaccion, string claveIdempotencia, out string referencia)
        {
            using SqlCommand comando = new("SELECT vch_pagoreferencia FROM PagoQR WHERE vch_pagoclaveidem = @clave", conexion, transaccion);
            comando.Parameters.AddWithValue("@clave", claveIdempotencia);
            object? valor = comando.ExecuteScalar();
            referencia = valor as string ?? string.Empty;
            return valor is not null;
        }

        public void Insertar(SqlConnection conexion, SqlTransaction transaccion, string referencia, int idQr, string origen,
                string destino, decimal importe, string empleado, string claveIdempotencia)
        {
            using SqlCommand comando = new(@"
                INSERT INTO PagoQR (vch_pagoreferencia, int_qrcodigo, chr_cuenorigen, chr_cuendestino, dec_pagoimporte,
                                    chr_emplcodigo, dtt_pagofecha, vch_pagoestado, vch_pagoclaveidem)
                VALUES (@referencia, @qr, @origen, @destino, @importe, @empleado, @fecha, 'APROBADO', @clave)", conexion, transaccion);
            comando.Parameters.AddWithValue("@referencia", referencia);
            comando.Parameters.AddWithValue("@qr", idQr);
            comando.Parameters.AddWithValue("@origen", origen);
            comando.Parameters.AddWithValue("@destino", destino);
            comando.Parameters.AddWithValue("@importe", importe);
            comando.Parameters.AddWithValue("@empleado", empleado);
            comando.Parameters.AddWithValue("@fecha", DateTime.Now);
            comando.Parameters.AddWithValue("@clave", claveIdempotencia);
            comando.ExecuteNonQuery();
        }

        public DatosPago? BuscarPago(string referencia)
        {
            using SqlConnection conexion = AccesoDB.ObtenerConexion();
            using SqlCommand comando = new(SQL_PAGOS + " WHERE p.vch_pagoreferencia = @referencia" + SIN_MEMORIA, conexion);
            comando.Parameters.AddWithValue("@referencia", referencia);
            using SqlDataReader lector = comando.ExecuteReader();
            return lector.Read() ? LeerPago(lector) : null;
        }

        /// <summary>Historial de pagos (de una cuenta, o todos si no se indica), del mas reciente al mas antiguo.</summary>
        public List<DatosPago> Listar(string? cuenta)
        {
            using SqlConnection conexion = AccesoDB.ObtenerConexion();
            string filtro = string.IsNullOrWhiteSpace(cuenta) ? string.Empty : " WHERE p.chr_cuenorigen = @cuenta OR p.chr_cuendestino = @cuenta";
            using SqlCommand comando = new(SQL_PAGOS + filtro + SIN_MEMORIA, conexion);
            if (filtro.Length > 0)
            {
                comando.Parameters.AddWithValue("@cuenta", cuenta!.Trim());
            }
            using SqlDataReader lector = comando.ExecuteReader();
            List<DatosPago> lista = new();
            while (lector.Read())
            {
                lista.Add(LeerPago(lector));
            }
            return lista.OrderByDescending(p => p.Fecha, StringComparer.Ordinal).ThenByDescending(p => p.Referencia, StringComparer.Ordinal).ToList();
        }

        private static DatosComercio LeerComercio(SqlDataReader l) => new()
        {
            Codigo = l.GetString(0),
            Nombre = l.GetString(1),
            Categoria = l.GetString(2),
            Cuenta = l.GetString(3),
            Moneda = l.GetString(4),
            Token = l.GetString(5).Trim(),
            Contenido = PREFIJO_QR + l.GetString(5).Trim()
        };

        private static DatosPago LeerPago(SqlDataReader l) => new()
        {
            Referencia = l.GetString(0),
            Comercio = l.GetString(1),
            CuentaOrigen = l.GetString(2),
            CuentaDestino = l.GetString(3),
            Importe = l.GetDecimal(4),
            Moneda = l.GetString(5),
            Fecha = l.GetDateTime(6).ToString("yyyy-MM-dd HH:mm:ss", CultureInfo.InvariantCulture),
            Estado = l.GetString(7)
        };
    }
}
