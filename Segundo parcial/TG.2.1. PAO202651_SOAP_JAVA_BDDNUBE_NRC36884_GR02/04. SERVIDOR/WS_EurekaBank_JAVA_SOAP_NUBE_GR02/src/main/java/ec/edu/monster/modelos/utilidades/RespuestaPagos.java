package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.util.ArrayList;
import java.util.List;

@JsonbPropertyOrder({"pagos"})
public class RespuestaPagos extends Respuesta {

    public List<DatosPago> pagos = new ArrayList<>();
}
