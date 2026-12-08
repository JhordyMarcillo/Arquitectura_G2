package ec.edu.monster.servicios;

import ec.edu.monster.datos.RepositorioAgencia;
import ec.edu.monster.integracion.ClienteOsrm;
import ec.edu.monster.modelos.utilidades.DatosAgencia;
import ec.edu.monster.modelos.utilidades.ExcepcionNegocio;
import ec.edu.monster.modelos.utilidades.FabricaRespuesta;
import ec.edu.monster.modelos.utilidades.RespuestaAgencias;
import ec.edu.monster.modelos.utilidades.RespuestaRutas;
import ec.edu.monster.modelos.utilidades.enums.CodigoRespuesta;
import java.sql.SQLException;

public class ServicioAgencias {

    private final RepositorioAgencia repositorio = new RepositorioAgencia();
    private final ClienteOsrm osrm = new ClienteOsrm();

    public RespuestaAgencias listar() throws SQLException {
        RespuestaAgencias r = FabricaRespuesta.exito(RespuestaAgencias::new, "Agencias consultadas correctamente");
        r.agencias = repositorio.listarActivas();
        return r;
    }

    public RespuestaRutas rutas(String codigo, double latitud, double longitud) throws SQLException {
        if (!(Math.abs(latitud) <= 90 && Math.abs(longitud) <= 180)) {
            throw new ExcepcionNegocio(CodigoRespuesta.DATOS_INCONSISTENTES, "Las coordenadas de origen no son validas");
        }
        DatosAgencia agencia = repositorio.buscar(codigo == null ? "" : codigo.trim());
        if (agencia == null) {
            throw new ExcepcionNegocio(CodigoRespuesta.AGENCIA_NO_EXISTE, "La agencia " + codigo + " no existe o esta inactiva");
        }
        RespuestaRutas r = FabricaRespuesta.exito(RespuestaRutas::new, "Rutas calculadas correctamente");
        r.agencia = agencia;
        r.latitudOrigen = latitud;
        r.longitudOrigen = longitud;
        r.rutas = osrm.obtenerRutas(latitud, longitud, agencia.latitud, agencia.longitud);
        return r;
    }
}
