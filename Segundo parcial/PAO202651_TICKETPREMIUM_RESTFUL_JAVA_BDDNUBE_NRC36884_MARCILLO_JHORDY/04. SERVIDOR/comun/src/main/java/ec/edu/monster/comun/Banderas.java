package ec.edu.monster.comun;

import java.util.HashMap;
import java.util.Map;

public final class Banderas {
    private static final Map<String, String> M = new HashMap<>();
    static {
        M.put("Alemania", "de");
        M.put("Arabia Saudita", "sa");
        M.put("Argelia", "dz");
        M.put("Argentina", "ar");
        M.put("Australia", "au");
        M.put("Austria", "at");
        M.put("Bélgica", "be");
        M.put("Bosnia y Herzegovina", "ba");
        M.put("Brasil", "br");
        M.put("Cabo Verde", "cv");
        M.put("Canadá", "ca");
        M.put("Chequia", "cz");
        M.put("Colombia", "co");
        M.put("Corea del Sur", "kr");
        M.put("Costa de Marfil", "ci");
        M.put("Croacia", "hr");
        M.put("Curazao", "cw");
        M.put("Ecuador", "ec");
        M.put("EE. UU.", "us");
        M.put("Egipto", "eg");
        M.put("Escocia", "gb-sct");
        M.put("España", "es");
        M.put("Francia", "fr");
        M.put("Ghana", "gh");
        M.put("Haití", "ht");
        M.put("Inglaterra", "gb-eng");
        M.put("Irak", "iq");
        M.put("Irán", "ir");
        M.put("Japón", "jp");
        M.put("Jordania", "jo");
        M.put("Marruecos", "ma");
        M.put("México", "mx");
        M.put("Noruega", "no");
        M.put("Nueva Zelanda", "nz");
        M.put("Países Bajos", "nl");
        M.put("Panamá", "pa");
        M.put("Paraguay", "py");
        M.put("Portugal", "pt");
        M.put("Qatar", "qa");
        M.put("RD Congo", "cd");
        M.put("Senegal", "sn");
        M.put("Sudáfrica", "za");
        M.put("Suecia", "se");
        M.put("Suiza", "ch");
        M.put("Túnez", "tn");
        M.put("Türkiye", "tr");
        M.put("Uruguay", "uy");
        M.put("Uzbekistán", "uz");
    }
    public static String url(String equipo) { return "https://flagcdn.com/w80/" + M.getOrDefault(equipo, "un") + ".png"; }
}
