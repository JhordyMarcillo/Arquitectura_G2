package ec.edu.monster.comun;

import ec.edu.monster.comun.Modelos.Partido;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Puntos conocidos del mapa de rutas: agencias EurekaBank (mashup anterior) y estadios. */
public final class Lugares {
    public static class Lugar {
        public final String nombre; public final double latitud, longitud; public final boolean agencia;
        public Lugar(String nombre, double latitud, double longitud, boolean agencia) { this.nombre = nombre; this.latitud = latitud; this.longitud = longitud; this.agencia = agencia; }
        @Override public String toString() { return nombre; }
    }
    private static Lugar a(String n, double la, double lo) { return new Lugar("EurekaBank " + n, la, lo, true); }
    public static Lugar estadio(Partido p) { return new Lugar(p.estadio, p.latitud, p.longitud, false); }
    public static List<Lugar> todos(List<Partido> partidos) {
        List<Lugar> l = new ArrayList<>(List.of(a("Centro", -0.220164, -78.512327), a("Norte", -0.151820, -78.484120), a("Valle", -0.292, -78.459),
            a("Sur", -0.295, -78.556), a("Cumbayá", -0.2, -78.431), a("Sangolquí", -0.331, -78.447)));
        Map<String, Lugar> estadios = new LinkedHashMap<>();
        for (Partido p : partidos) estadios.putIfAbsent(p.estadioCodigo, estadio(p));
        l.addAll(estadios.values());
        return l;
    }
}
