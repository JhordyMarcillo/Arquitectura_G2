package com.eurekabank.integration;

import com.eurekabank.model.TasaCambio;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cliente de la API REST externa Frankfurter (tipos de cambio de referencia, sin API key).
 * GET https://api.frankfurter.dev/v2/rate/{origen}/{destino}
 * Respuesta: {"date":"2026-11-30","base":"USD","quote":"EUR","rate":0.91319}
 *
 * Incluye una caché en memoria de 30 minutos: si la API no responde, se usa la última tasa conocida.
 */
public class FrankfurterClient {

    private static final String BASE_URL = "https://api.frankfurter.dev/v2/rate/";
    private static final Duration VIGENCIA_CACHE = Duration.ofMinutes(30);
    private static final Map<String, Entrada> CACHE = new ConcurrentHashMap<>();

    private record Entrada(TasaCambio tasa, long momento) { }

    private final HttpClient client;
    private final ObjectMapper mapper;

    public FrankfurterClient() {
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.mapper = new ObjectMapper();
    }

    public TasaCambio obtenerTasa(String origen, String destino) {
        String clave = origen + "/" + destino;
        Entrada enCache = CACHE.get(clave);
        if (enCache != null && System.currentTimeMillis() - enCache.momento() < VIGENCIA_CACHE.toMillis()) {
            return enCache.tasa();
        }
        String url = BASE_URL + origen.toLowerCase(Locale.ROOT) + "/" + destino.toLowerCase(Locale.ROOT);
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new ServicioExternoException(
                        "Frankfurter respondió HTTP " + response.statusCode() + " para " + clave);
            }
            JsonNode json = mapper.readTree(response.body());
            if (json.get("rate") == null) {
                throw new ServicioExternoException("Respuesta sin tasa para " + clave);
            }
            TasaCambio tasa = new TasaCambio(
                    json.path("base").asText(origen),
                    json.path("quote").asText(destino),
                    json.get("rate").decimalValue(),
                    json.path("date").asText(""));
            CACHE.put(clave, new Entrada(tasa, System.currentTimeMillis()));
            return tasa;
        } catch (ServicioExternoException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServicioExternoException("Consulta interrumpida", e);
        } catch (Exception e) {
            // Resiliencia: si el servicio externo falla, se usa la última tasa conocida
            if (enCache != null) {
                return enCache.tasa();
            }
            throw new ServicioExternoException("No se pudo consultar la tasa de cambio", e);
        }
    }

    /** Error del servicio externo, distinto de un error de validación del usuario. */
    public static class ServicioExternoException extends RuntimeException {
        public ServicioExternoException(String mensaje) { super(mensaje); }
        public ServicioExternoException(String mensaje, Throwable causa) { super(mensaje, causa); }
    }
}
