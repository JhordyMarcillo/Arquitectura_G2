package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;

@JsonbPropertyOrder({"pago", "saldo", "repetido"})
public class RespuestaPago extends Respuesta {

    public DatosPago pago;
    public BigDecimal saldo;
    public boolean repetido;
}
