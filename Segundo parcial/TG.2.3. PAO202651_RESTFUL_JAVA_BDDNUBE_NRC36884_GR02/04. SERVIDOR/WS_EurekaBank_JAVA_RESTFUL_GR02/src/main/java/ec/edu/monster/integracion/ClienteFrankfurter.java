package ec.edu.monster.integracion;

import ec.edu.monster.modelos.utilidades.ExcepcionNegocio;
import ec.edu.monster.modelos.utilidades.RespuestaTasa;
import ec.edu.monster.modelos.utilidades.enums.CodigoRespuesta;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Tasas de cambio de Frankfurter, con cache de 30 minutos y respaldo si la API falla. */
public class ClienteFrankfurter {

    public static final List<String> MONEDAS = List.of("PEN", "USD", "EUR", "GBP", "JPY", "CAD", "MXN", "COP", "BRL", "CHF", "CNY");
    private static final Duration VIGENCIA = Duration.ofMinutes(30);
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private static final Map<String, Guardada> CACHE = new ConcurrentHashMap<>();

    private record Guardada(Instant momento, String de, String a, BigDecimal tasa, String fecha) {
    }

    public RespuestaTasa obtenerTasa(String de, String a) {
        String origen = validar(de);
        String destino = validar(a);
        if (origen.equals(destino)) {
            return tasa(origen, destino, BigDecimal.ONE, LocalDate.now().toString());
        }
        String clave = origen + "/" + destino;
        Guardada g = CACHE.get(clave);
        if (g != null && Duration.between(g.momento(), Instant.now()).compareTo(VIGENCIA) < 0) {
            return tasa(g.de(), g.a(), g.tasa(), g.fecha());
        }
        try {
            HttpRequest peticion = HttpRequest.newBuilder(URI.create("https://api.frankfurter.dev/v2/rate/" + clave))
                    .timeout(Duration.ofSeconds(8)).GET().build();
            HttpResponse<String> respuesta = HTTP.send(peticion, HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() != 200) {
                throw new IOException("HTTP " + respuesta.statusCode());
            }
            try (JsonReader lector = Json.createReader(new StringReader(respuesta.body()))) {
                JsonObject json = lector.readObject();
                g = new Guardada(Instant.now(), origen, destino, json.getJsonNumber("rate").bigDecimalValue(), json.getString("date", ""));
            }
            CACHE.put(clave, g);
            return tasa(g.de(), g.a(), g.tasa(), g.fecha());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException e) {
            // se usa la ultima tasa guardada, si la hay
        }
        if (g != null) {
            return tasa(g.de(), g.a(), g.tasa(), g.fecha());
        }
        throw new ExcepcionNegocio(CodigoRespuesta.SERVICIO_EXTERNO,
                "El servicio de tasas de cambio (Frankfurter) no esta disponible en este momento");
    }

    public static String validar(String moneda) {
        String codigo = moneda == null ? "" : moneda.trim().toUpperCase(Locale.ROOT);
        if (!MONEDAS.contains(codigo)) {
            throw new ExcepcionNegocio(CodigoRespuesta.DATOS_INCONSISTENTES,
                    "Moneda no soportada: '" + codigo + "'. Use una de: " + String.join(", ", MONEDAS));
        }
        return codigo;
    }

    private static RespuestaTasa tasa(String de, String a, BigDecimal valor, String fecha) {
        RespuestaTasa r = new RespuestaTasa();
        r.de = de;
        r.a = a;
        r.tasa = valor;
        r.fecha = fecha;
        return r;
    }
}
