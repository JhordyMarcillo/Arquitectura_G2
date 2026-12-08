package ec.edu.monster.modelos;

import java.util.ArrayList;
import java.util.List;

public class RespuestaRutas extends Respuesta {

    public DatosAgencia agencia;
    public double latitudOrigen;
    public double longitudOrigen;
    public List<DatosRuta> rutas = new ArrayList<>();
}
