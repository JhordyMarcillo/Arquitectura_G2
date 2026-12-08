package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.util.ArrayList;
import java.util.List;

@JsonbPropertyOrder({"comercios"})
public class RespuestaComercios extends Respuesta {

    public List<DatosComercio> comercios = new ArrayList<>();
}
