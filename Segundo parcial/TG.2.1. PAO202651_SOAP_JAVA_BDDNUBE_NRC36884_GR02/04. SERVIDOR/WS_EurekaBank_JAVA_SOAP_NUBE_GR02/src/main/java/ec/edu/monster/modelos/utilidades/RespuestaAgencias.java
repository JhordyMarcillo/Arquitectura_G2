package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.util.ArrayList;
import java.util.List;

@JsonbPropertyOrder({"agencias"})
public class RespuestaAgencias extends Respuesta {

    public List<DatosAgencia> agencias = new ArrayList<>();
}
