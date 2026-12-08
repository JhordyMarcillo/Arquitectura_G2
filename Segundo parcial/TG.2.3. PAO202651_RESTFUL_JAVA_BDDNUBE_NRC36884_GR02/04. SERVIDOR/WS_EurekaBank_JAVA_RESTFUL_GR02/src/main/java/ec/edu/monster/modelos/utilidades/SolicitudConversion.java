package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;

@JsonbPropertyOrder({"de", "a", "monto"})
public class SolicitudConversion {

    public String de = "";
    public String a = "";
    public BigDecimal monto;
}
