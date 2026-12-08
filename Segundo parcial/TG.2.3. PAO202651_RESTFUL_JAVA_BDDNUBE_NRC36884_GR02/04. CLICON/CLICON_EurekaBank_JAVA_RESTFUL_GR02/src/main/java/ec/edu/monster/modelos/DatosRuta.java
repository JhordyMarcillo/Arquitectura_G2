package ec.edu.monster.modelos;

import java.util.ArrayList;
import java.util.List;

public class DatosRuta {

    public int numero;
    public double distanciaMetros;
    public double duracionSegundos;
    public boolean masRapida;
    public boolean masCorta;
    public List<Punto> trazado = new ArrayList<>();
    public List<String> indicaciones = new ArrayList<>();

    public String distanciaTexto() {
        return distanciaMetros >= 1000 ? String.format(java.util.Locale.ROOT, "%.1f km", distanciaMetros / 1000) : Math.round(distanciaMetros) + " m";
    }

    public String duracionTexto() {
        long minutos = Math.round(duracionSegundos / 60);
        return minutos >= 60 ? (minutos / 60) + " h " + (minutos % 60) + " min" : minutos + " min";
    }
}
