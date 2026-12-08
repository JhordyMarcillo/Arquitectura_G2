package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;

@JsonbPropertyOrder({"referencia", "comercio", "cuentaOrigen", "cuentaDestino", "importe", "moneda", "fecha", "estado"})
public class DatosPago {

    public String referencia = "";
    public String comercio = "";
    public String cuentaOrigen = "";
    public String cuentaDestino = "";
    public BigDecimal importe;
    public String moneda = "";
    public String fecha = "";
    public String estado = "";
}
