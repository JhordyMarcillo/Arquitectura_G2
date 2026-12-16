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

    /** Destino elegido en el mapa: llega en el lugar del codigo como "PUNTO:latitud,longitud". */
    private static DatosAgencia puntoLibre(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase(java.util.Locale.ROOT).startsWith("PUNTO:")) {
            return null;
        }
        try {
            String[] p = codigo.trim().substring(6).split(",");
            DatosAgencia destino = new DatosAgencia();
            destino.codigo = "PUNTO";
            destino.nombre = "Destino elegido";
            destino.latitud = Double.parseDouble(p[0]);
            destino.longitud = Double.parseDouble(p[1]);
            if (p.length == 2 && Math.abs(destino.latitud) <= 90 && Math.abs(destino.longitud) <= 180) {
                return destino;
            }
        } catch (RuntimeException e) {
            // formato invalido: se informa abajo
        }
        throw new ExcepcionNegocio(CodigoRespuesta.DATOS_INCONSISTENTES, "Las coordenadas de destino no son validas");
    }

    public RespuestaRutas rutas(String codigo, double latitud, double longitud) throws SQLException {
        if (!(Math.abs(latitud) <= 90 && Math.abs(longitud) <= 180)) {
            throw new ExcepcionNegocio(CodigoRespuesta.DATOS_INCONSISTENTES, "Las coordenadas de origen no son validas");
        }
        DatosAgencia agencia = puntoLibre(codigo);
        if (agencia == null) {
            agencia = repositorio.buscar(codigo == null ? "" : codigo.trim());
        }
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
