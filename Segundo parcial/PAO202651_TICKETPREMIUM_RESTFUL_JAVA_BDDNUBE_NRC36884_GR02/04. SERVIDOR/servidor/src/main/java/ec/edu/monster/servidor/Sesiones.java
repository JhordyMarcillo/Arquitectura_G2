package ec.edu.monster.servidor;

import ec.edu.monster.comun.Modelos.Sesion;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class Sesiones {
    private record Activa(Sesion s, Instant vence) { }
    private static final Map<String, Activa> ACTIVAS = new ConcurrentHashMap<>();

    static void crear(Sesion s) {
        s.token = UUID.randomUUID().toString().replace("-", "");
        ACTIVAS.put(s.token, new Activa(s, Instant.now().plusSeconds(8 * 3600)));
    }
    static Sesion exigir(String cabecera) {
        Activa a = cabecera != null && cabecera.startsWith("Bearer ") ? ACTIVAS.get(cabecera.substring(7)) : null;
        if (a == null || a.vence().isBefore(Instant.now())) throw new Fallo(401, "Sesion no valida. Vuelva a ingresar.");
        return a.s();
    }
}
