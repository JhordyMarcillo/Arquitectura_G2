package ec.edu.monster.servidor;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/** Variable de entorno o linea NOMBRE=valor de "03. BDD/.env" (se busca subiendo carpetas). */
final class Config {
    static String valor(String nombre, String porDefecto) {
        String v = System.getenv(nombre);
        if (v != null && !v.isEmpty()) return v;
        for (Path d = Path.of("").toAbsolutePath(); d != null; d = d.getParent()) {
            Path f = d.resolve("03. BDD").resolve(".env");
            if (!Files.exists(f)) continue;
            try {
                for (String l : Files.readAllLines(f, StandardCharsets.UTF_8))
                    if (l.startsWith(nombre + "=")) return l.substring(nombre.length() + 1).trim();
            } catch (java.io.IOException e) { throw new IllegalStateException(e); }
        }
        return porDefecto;
    }
    /** Fecha simulada: inicio de la tercera fecha del Mundial. */
    static LocalDate hoy() { return LocalDate.parse(valor("FECHA_SISTEMA", "2030-06-24")); }
}
