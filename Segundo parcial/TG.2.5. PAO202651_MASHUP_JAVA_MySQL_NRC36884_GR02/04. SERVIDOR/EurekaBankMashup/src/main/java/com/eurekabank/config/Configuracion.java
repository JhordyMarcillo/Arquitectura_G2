package com.eurekabank.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Configuracion externa de la aplicacion (fuera del codigo y del repositorio).
 *
 * Orden de busqueda de cada clave:
 *   1. Variable de entorno (por ejemplo MASHUP_DB_URL para "db.url").
 *   2. Archivo %USERPROFILE%\.eurekabank\mashup.properties (o el indicado en MASHUP_CONFIG).
 *
 * El archivo se vuelve a leer si cambia, asi se puede probar la caida de la API externa
 * sin reiniciar Payara.
 */
public final class Configuracion {

    private static final Path ARCHIVO = Path.of(
            System.getenv("MASHUP_CONFIG") != null
                    ? System.getenv("MASHUP_CONFIG")
                    : System.getProperty("user.home") + "/.eurekabank/mashup.properties");

    private static Properties propiedades = new Properties();
    private static long fechaLectura = -1;

    private Configuracion() {
    }

    public static String obtener(String clave, String valorPorDefecto) {
        String variable = System.getenv("MASHUP_" + clave.toUpperCase().replace('.', '_'));
        if (variable != null && !variable.isBlank()) {
            return variable.trim();
        }
        String valor = leerArchivo().getProperty(clave);
        return valor == null || valor.isBlank() ? valorPorDefecto : valor.trim();
    }

    public static String obtenerObligatoria(String clave) {
        String valor = obtener(clave, null);
        if (valor == null) {
            throw new IllegalStateException("Falta la configuracion '" + clave
                    + "'. Definala en " + ARCHIVO + " o en la variable MASHUP_"
                    + clave.toUpperCase().replace('.', '_'));
        }
        return valor;
    }

    private static synchronized Properties leerArchivo() {
        try {
            long modificado = Files.exists(ARCHIVO) ? Files.getLastModifiedTime(ARCHIVO).toMillis() : 0;
            if (modificado != fechaLectura) {
                Properties nuevas = new Properties();
                if (modificado > 0) {
                    try (InputStream entrada = Files.newInputStream(ARCHIVO)) {
                        nuevas.load(entrada);
                    }
                }
                propiedades = nuevas;
                fechaLectura = modificado;
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO, e);
        }
        return propiedades;
    }
}
