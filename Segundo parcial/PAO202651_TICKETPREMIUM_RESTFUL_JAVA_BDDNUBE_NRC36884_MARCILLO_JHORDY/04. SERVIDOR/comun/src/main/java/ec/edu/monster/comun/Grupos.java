package ec.edu.monster.comun;

import java.util.HashMap;
import java.util.Map;

/** Grupos del sorteo del Mundial (la base de datos no los guarda). */
public final class Grupos {
    private static final Map<String, Character> POR_EQUIPO = new HashMap<>();
    static {
        String[] grupos = {"México,Sudáfrica,Corea del Sur,Chequia", "Canadá,Bosnia y Herzegovina,Qatar,Suiza",
            "Brasil,Marruecos,Haití,Escocia", "EE. UU.,Paraguay,Australia,Türkiye", "Alemania,Curazao,Costa de Marfil,Ecuador",
            "Países Bajos,Japón,Suecia,Túnez", "Bélgica,Egipto,Irán,Nueva Zelanda", "España,Cabo Verde,Arabia Saudita,Uruguay",
            "Francia,Senegal,Irak,Noruega", "Argentina,Argelia,Austria,Jordania", "Portugal,RD Congo,Uzbekistán,Colombia", "Inglaterra,Croacia,Ghana,Panamá"};
        for (int i = 0; i < grupos.length; i++) for (String e : grupos[i].split(",")) POR_EQUIPO.put(e, (char) ('A' + i));
    }
    public static String de(String equipo) { Character g = POR_EQUIPO.get(equipo); return g == null ? "Eliminatorias" : "Grupo " + g; }
}
