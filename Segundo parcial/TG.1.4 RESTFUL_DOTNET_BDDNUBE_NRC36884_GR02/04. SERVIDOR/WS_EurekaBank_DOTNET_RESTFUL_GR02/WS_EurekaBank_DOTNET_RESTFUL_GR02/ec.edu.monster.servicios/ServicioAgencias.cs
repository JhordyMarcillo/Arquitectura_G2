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

        public RespuestaRutas Rutas(string codigo, double latitud, double longitud)
        {
            if (latitud is < -90 or > 90 || longitud is < -180 or > 180)
            {
                throw new ExcepcionNegocio(CodigosRespuesta.DATOS_INCONSISTENTES, "Las coordenadas de origen no son validas");
            }
            DatosAgencia agencia = repositorio.Buscar(codigo.Trim())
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
