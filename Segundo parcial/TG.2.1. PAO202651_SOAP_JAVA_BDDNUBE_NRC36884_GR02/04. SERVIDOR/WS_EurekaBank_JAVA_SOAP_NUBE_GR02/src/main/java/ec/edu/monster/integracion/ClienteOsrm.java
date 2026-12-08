package ec.edu.monster.integracion;

import ec.edu.monster.modelos.utilidades.DatosRuta;
import ec.edu.monster.modelos.utilidades.ExcepcionNegocio;
import ec.edu.monster.modelos.utilidades.Punto;
import ec.edu.monster.modelos.utilidades.enums.CodigoRespuesta;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Rutas por carretera con OSRM. Si no devuelve alternativas se piden variantes por un punto desviado a cada lado,
 * y se marcan la mas rapida y la mas corta.
 */
public class ClienteOsrm {

    private static final String URL = "https://router.project-osrm.org/route/v1/driving/";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public List<DatosRuta> obtenerRutas(double latO, double lonO, double latD, double lonD) {
        try {
            double[] origen = {lonO, latO};
            double[] destino = {lonD, latD};
            List<DatosRuta> rutas = new ArrayList<>(consultar(true, origen, destino));
            if (rutas.size() < 2) {
                double dLat = latD - latO;
                double dLon = lonD - lonO;
                double largo = Math.max(Math.hypot(dLat, dLon), 1e-9);
                double k = Math.max(0.006, largo * 0.25);
                for (int lado : new int[]{1, -1}) {
                    double[] desvio = {(lonO + lonD) / 2 + lado * (-dLat / largo) * k, (latO + latD) / 2 + lado * (dLon / largo) * k};
                    try {
                        rutas.addAll(consultar(false, origen, desvio, destino));
                    } catch (IOException e) {
                        // una variante que falla no impide mostrar las demas
                    }
                }
            }
            List<DatosRuta> unicas = new ArrayList<>();
            for (DatosRuta r : rutas) {
                if (unicas.size() < 4 && unicas.stream().noneMatch(u -> Math.abs(u.distanciaMetros - r.distanciaMetros) < 50
                        && Math.abs(u.duracionSegundos - r.duracionSegundos) < 30)) {
                    unicas.add(r);
                }
            }
            if (unicas.isEmpty()) {
                throw new IOException("sin rutas");
            }
            for (int i = 0; i < unicas.size(); i++) {
                unicas.get(i).numero = i + 1;
            }
            unicas.stream().min(Comparator.comparingDouble(r -> r.duracionSegundos)).get().masRapida = true;
            unicas.stream().min(Comparator.comparingDouble(r -> r.distanciaMetros)).get().masCorta = true;
            return unicas;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw noDisponible();
        } catch (IOException | RuntimeException e) {
            throw noDisponible();
        }
    }

    private static ExcepcionNegocio noDisponible() {
        return new ExcepcionNegocio(CodigoRespuesta.SERVICIO_EXTERNO, "El servicio de rutas (OSRM) no esta disponible en este momento");
    }

    private static List<DatosRuta> consultar(boolean alternativas, double[]... puntos) throws IOException, InterruptedException {
        StringBuilder coordenadas = new StringBuilder();
        for (double[] p : puntos) {
            coordenadas.append(coordenadas.length() > 0 ? ";" : "").append(String.format(Locale.ROOT, "%.7f,%.7f", p[0], p[1]));
        }
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(URL + coordenadas + "?alternatives=" + alternativas
                + "&overview=full&geometries=geojson&steps=true"))
                // el servidor publico de OSRM rechaza las peticiones sin identificacion del cliente
                .header("User-Agent", "EurekaBankServer/1.0 (proyecto academico)")
                .timeout(Duration.ofSeconds(15)).GET().build();
        HttpResponse<String> respuesta = HTTP.send(peticion, HttpResponse.BodyHandlers.ofString());
        if (respuesta.statusCode() != 200) {
            throw new IOException("HTTP " + respuesta.statusCode());
        }
        List<DatosRuta> rutas = new ArrayList<>();
        try (JsonReader lector = Json.createReader(new StringReader(respuesta.body()))) {
            JsonObject raiz = lector.readObject();
            for (JsonObject ruta : raiz.getJsonArray("routes").getValuesAs(JsonObject.class)) {
                DatosRuta datos = new DatosRuta();
                datos.distanciaMetros = redondear(ruta.getJsonNumber("distance").doubleValue(), 10);
                datos.duracionSegundos = redondear(ruta.getJsonNumber("duration").doubleValue(), 10);
                JsonArray linea = ruta.getJsonObject("geometry").getJsonArray("coordinates");
                int salto = Math.max(1, (int) Math.ceil(linea.size() / 400.0));
                for (int i = 0; i < linea.size(); i++) {
                    if (i % salto == 0 || i == linea.size() - 1) {
                        JsonArray p = linea.getJsonArray(i);
                        datos.trazado.add(new Punto(redondear(p.getJsonNumber(1).doubleValue(), 1_000_000),
                            redondear(p.getJsonNumber(0).doubleValue(), 1_000_000)));
                    }
                }
                for (JsonObject tramo : ruta.getJsonArray("legs").getValuesAs(JsonObject.class)) {
                    for (JsonObject paso : tramo.getJsonArray("steps").getValuesAs(JsonObject.class)) {
                        datos.indicaciones.add(describir(paso));
                    }
                }
                rutas.add(datos);
            }
        }
        return rutas;
    }

    private static double redondear(double valor, double factor) {
        return Math.round(valor * factor) / factor;
    }

    private static String describir(JsonObject paso) {
        JsonObject maniobra = paso.getJsonObject("maneuver");
        String giro = switch (maniobra.getString("modifier", "")) {
            case "left" -> "a la izquierda";
            case "right" -> "a la derecha";
            case "straight" -> "recto";
            case "slight left" -> "ligeramente a la izquierda";
            case "slight right" -> "ligeramente a la derecha";
            case "sharp left" -> "cerrado a la izquierda";
            case "sharp right" -> "cerrado a la derecha";
            case "uturn" -> "en U";
            default -> "";
        };
        String nombre = paso.getString("name", "");
        String via = nombre.isEmpty() ? "" : " por " + nombre;
        String texto = switch (maniobra.getString("type", "")) {
            case "depart" -> "Salga" + via;
            case "arrive" -> "Llego a la agencia";
            case "turn", "end of road" -> "Gire " + giro + via;
            case "roundabout", "rotary" -> "En la redondel tome la salida " + maniobra.getInt("exit", 1) + via;
            case "merge" -> "Incorporese" + via;
            case "fork" -> "En la bifurcacion siga " + giro + via;
            default -> "Continue" + (giro.isEmpty() ? "" : " " + giro) + via;
        };
        double distancia = paso.getJsonNumber("distance").doubleValue();
        if (distancia >= 1000) {
            texto += String.format(Locale.ROOT, " (%.1f km)", distancia / 1000);
        } else if (distancia > 0) {
            texto += " (" + Math.round(distancia) + " m)";
        }
        return texto;
    }
}
