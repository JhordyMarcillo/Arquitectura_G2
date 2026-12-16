using ec.edu.monster.datos;
using ec.edu.monster.integracion;
using ec.edu.monster.modelos.utilidades;

namespace ec.edu.monster.servicios
{
    /// <summary>Agencias activas de la base de datos y rutas hacia ellas (OSRM).</summary>
    public class ServicioAgencias
    {
        private readonly RepositorioAgencia repositorio = new();
        private readonly ClienteOsrm osrm = new();

        public RespuestaAgencias Listar()
        {
            RespuestaAgencias respuesta = Respuesta.Exito<RespuestaAgencias>("Agencias consultadas correctamente");
            respuesta.Agencias = repositorio.ListarActivas();
            return respuesta;
        }

        /// <summary>Destino elegido en el mapa: llega en el lugar del codigo como "PUNTO:latitud,longitud".</summary>
        private static DatosAgencia? PuntoLibre(string codigo)
        {
            if (!codigo.StartsWith("PUNTO:", StringComparison.OrdinalIgnoreCase))
            {
                return null;
            }
            string[] p = codigo[6..].Split(',');
            System.Globalization.CultureInfo c = System.Globalization.CultureInfo.InvariantCulture;
            if (p.Length != 2 || !double.TryParse(p[0], System.Globalization.NumberStyles.Float, c, out double lat)
                    || !double.TryParse(p[1], System.Globalization.NumberStyles.Float, c, out double lon)
                    || lat is < -90 or > 90 || lon is < -180 or > 180)
            {
                throw new ExcepcionNegocio(CodigosRespuesta.DATOS_INCONSISTENTES, "Las coordenadas de destino no son validas");
            }
            return new DatosAgencia { Codigo = "PUNTO", Nombre = "Destino elegido", Latitud = lat, Longitud = lon };
        }

        public RespuestaRutas Rutas(string codigo, double latitud, double longitud)
        {
            if (latitud is < -90 or > 90 || longitud is < -180 or > 180)
            {
                throw new ExcepcionNegocio(CodigosRespuesta.DATOS_INCONSISTENTES, "Las coordenadas de origen no son validas");
            }
            DatosAgencia agencia = PuntoLibre(codigo.Trim()) ?? repositorio.Buscar(codigo.Trim())
                    ?? throw new ExcepcionNegocio(CodigosRespuesta.AGENCIA_NO_EXISTE, "La agencia " + codigo + " no existe o esta inactiva",
                            StatusCodes.Status404NotFound);

            RespuestaRutas respuesta = Respuesta.Exito<RespuestaRutas>("Rutas calculadas correctamente");
            respuesta.Agencia = agencia;
            respuesta.LatitudOrigen = latitud;
            respuesta.LongitudOrigen = longitud;
            respuesta.Rutas = osrm.ObtenerRutas(latitud, longitud, agencia.Latitud, agencia.Longitud);
            return respuesta;
        }
    }
}
