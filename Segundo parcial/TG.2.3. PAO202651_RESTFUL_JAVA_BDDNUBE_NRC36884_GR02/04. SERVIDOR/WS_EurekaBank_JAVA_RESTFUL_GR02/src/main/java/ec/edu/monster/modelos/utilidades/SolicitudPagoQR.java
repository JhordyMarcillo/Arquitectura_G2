package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;

@JsonbPropertyOrder({"codigo", "cuentaOrigen", "claveOrigen", "importe", "claveIdempotencia"})
public class SolicitudPagoQR {

    public String codigo = "";
    public String cuentaOrigen = "";
    public String claveOrigen = "";
    public BigDecimal importe;
    public String claveIdempotencia = "";
}
