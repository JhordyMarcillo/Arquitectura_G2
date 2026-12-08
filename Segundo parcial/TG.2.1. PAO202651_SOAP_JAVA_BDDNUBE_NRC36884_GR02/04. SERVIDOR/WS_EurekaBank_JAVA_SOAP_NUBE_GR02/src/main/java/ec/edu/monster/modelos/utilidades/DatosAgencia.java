package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;

@JsonbPropertyOrder({"codigo", "nombre", "direccion", "ciudad", "provincia", "telefono", "correo", "latitud", "longitud", "horario", "servicios"})
public class DatosAgencia {

    public String codigo = "";
    public String nombre = "";
    public String direccion = "";
    public String ciudad = "";
    public String provincia = "";
    public String telefono = "";
    public String correo = "";
    public double latitud;
    public double longitud;
    public String horario = "";
    public String servicios = "";
}
