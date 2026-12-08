package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.util.ArrayList;
import java.util.List;

@JsonbPropertyOrder({"monedas"})
public class RespuestaMonedas extends Respuesta {

    public List<String> monedas = new ArrayList<>();
}
