package com.eurekabank.integration;

import com.eurekabank.config.Configuracion;
import com.eurekabank.model.TasaCambio;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;

/**
 * Cliente de la API REST publica Frankfurter (tasas de referencia, sin API key).
 * GET https://api.frankfurter.dev/v2/rate/{origen}/{destino}
 *   -> {"date":"2026-11-30","base":"USD","quote":"EUR","rate":0.91305}
 */
public class FrankfurterClient implements ProveedorTasasCambio {

    private static final String URL_POR_DEFECTO = "https://api.frankfurter.dev/v2";

    private final HttpClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public FrankfurterClient() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    @Override
    public TasaCambio obtenerTasa(String origen, String destino) {
        // La URL base se puede cambiar en la configuracion (asi se prueba la caida del servicio)
        String base = Configuracion.obtener("fx.url", URL_POR_DEFECTO);
        String url = base + "/rate/" + origen.toLowerCase() + "/" + destino.toLowerCase();
        HttpResponse<String> response;
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ServicioExternoException("El servicio de tasas de cambio no está disponible", false, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServicioExternoException("La consulta de la tasa fue interrumpida", false, e);
        }

        if (response.statusCode() == 404 || response.statusCode() == 422) {
            throw new ServicioExternoException(
                    "La moneda " + origen + " o " + destino + " no está admitida por el servicio", true, null);
        }
        if (response.statusCode() != 200) {
            throw new ServicioExternoException(
                    "El servicio de tasas respondió con el código " + response.statusCode(), false, null);
        }
        try {
            JsonNode json = mapper.readTree(response.body());
            return new TasaCambio(
                    json.get("base").asText(),
                    json.get("quote").asText(),
                    json.get("rate").decimalValue(),
                    LocalDate.parse(json.get("date").asText()),
                    "Frankfurter");
        } catch (IOException | RuntimeException e) {
            throw new ServicioExternoException("La respuesta del servicio de tasas no es válida", false, e);
        }
    }
}
