package ec.edu.monster.modelos.utilidades;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.util.ArrayList;
import java.util.List;

@JsonbPropertyOrder({"numero", "distanciaMetros", "duracionSegundos", "masRapida", "masCorta", "trazado", "indicaciones"})
public class DatosRuta {

    public int numero;
    public double distanciaMetros;
    public double duracionSegundos;
    public boolean masRapida;
    public boolean masCorta;
    public List<double[]> trazado = new ArrayList<>();
    public List<String> indicaciones = new ArrayList<>();
}
