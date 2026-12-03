using ec.edu.monster.modelos.utilidades;
using Microsoft.Data.SqlClient;

namespace ec.edu.monster.datos
{
    public class RepositorioAgencia
    {
        private const string SQL = @"
            SELECT chr_agencodigo, vch_agennombre, vch_agendireccion, vch_agenciudad, vch_agenprovincia,
                   ISNULL(vch_agentelefono, ''), ISNULL(vch_agencorreo, ''), dec_agenlatitud, dec_agenlongitud,
                   ISNULL(vch_agenhorario, ''), ISNULL(vch_agenservicios, '')
            FROM Agencia
            WHERE vch_agenestado = 'ACTIVA'";

        public List<DatosAgencia> ListarActivas()
        {
            using SqlConnection conexion = AccesoDB.ObtenerConexion();
            using SqlCommand comando = new(SQL + " ORDER BY chr_agencodigo", conexion);
            using SqlDataReader lector = comando.ExecuteReader();
            List<DatosAgencia> lista = new();
            while (lector.Read())
            {
                lista.Add(Leer(lector));
            }
            return lista;
        }

        public DatosAgencia? Buscar(string codigo)
        {
            using SqlConnection conexion = AccesoDB.ObtenerConexion();
            using SqlCommand comando = new(SQL + " AND chr_agencodigo = @codigo", conexion);
            comando.Parameters.AddWithValue("@codigo", codigo);
            using SqlDataReader lector = comando.ExecuteReader();
            return lector.Read() ? Leer(lector) : null;
        }

        private static DatosAgencia Leer(SqlDataReader l) => new()
        {
            Codigo = l.GetString(0),
            Nombre = l.GetString(1),
            Direccion = l.GetString(2),
            Ciudad = l.GetString(3),
            Provincia = l.GetString(4),
            Telefono = l.GetString(5),
            Correo = l.GetString(6),
            Latitud = (double)l.GetDecimal(7),
            Longitud = (double)l.GetDecimal(8),
            Horario = l.GetString(9),
            Servicios = l.GetString(10)
        };
    }
}
