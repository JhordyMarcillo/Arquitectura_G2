package ec.edu.monster.servidor;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Llamadas REST a otros servicios (Federacion, Banco y los mashups). */
final class Remoto {
    private static final HttpClient HTTP = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(8)).build();

    static String pedir(String metodo, String url, Object cuerpo) {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30))
            .header("User-Agent", "TicketPremium/1.0").header("Content-Type", "application/json");
        b.method(metodo, cuerpo == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(Json.GSON.toJson(cuerpo)));
        try {
            HttpResponse<String> r = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() >= 400) throw new Fallo(502, "El servicio respondio " + r.statusCode() + ": " + url);
            return r.body();
        } catch (java.io.IOException e) { throw new Fallo(502, "No se pudo consultar " + url); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new Fallo(502, "Consulta interrumpida."); }
    }
    static <T> T pedir(java.lang.reflect.Type tipo, String metodo, String url, Object cuerpo) { return Json.GSON.fromJson(pedir(metodo, url, cuerpo), tipo); }
}
