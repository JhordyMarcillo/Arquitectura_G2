package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;

@JsonbPropertyOrder({"de", "a", "monto", "tasa", "resultado", "fecha", "cuenta"})
public class RespuestaConversion extends Respuesta {

    public String de = "";
    public String a = "";
    public BigDecimal monto;
    public BigDecimal tasa;
    public BigDecimal resultado;
    public String fecha = "";
    public String cuenta;
}
