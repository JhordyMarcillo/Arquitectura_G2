package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;

@JsonbPropertyOrder({"codigo", "nombre", "categoria", "cuenta", "moneda", "token", "contenido"})
public class DatosComercio {

    public String codigo = "";
    public String nombre = "";
    public String categoria = "";
    public String cuenta;
    public String moneda = "";
    public String token = "";
    public String contenido = "";
}
