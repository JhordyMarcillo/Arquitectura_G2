package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;

@JsonbPropertyOrder({"de", "a", "tasa", "fecha"})
public class RespuestaTasa extends Respuesta {

    public String de = "";
    public String a = "";
    public BigDecimal tasa;
    public String fecha = "";
}
