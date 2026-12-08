package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;

@JsonbPropertyOrder({"comercio"})
public class RespuestaComercio extends Respuesta {

    public DatosComercio comercio;
}
