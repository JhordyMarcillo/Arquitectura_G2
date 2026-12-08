package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.util.ArrayList;
import java.util.List;

@JsonbPropertyOrder({"agencia", "latitudOrigen", "longitudOrigen", "rutas"})
public class RespuestaRutas extends Respuesta {

    public DatosAgencia agencia;
    public double latitudOrigen;
    public double longitudOrigen;
    public List<DatosRuta> rutas = new ArrayList<>();
}
