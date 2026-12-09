package ec.edu.monster.servicios;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import ec.edu.monster.modelos.ExcepcionServicio;
import ec.edu.monster.modelos.Punto;
import ec.edu.monster.modelos.RespuestaAgencias;
import ec.edu.monster.modelos.RespuestaComercio;
import ec.edu.monster.modelos.RespuestaComercios;
import ec.edu.monster.modelos.RespuestaConversion;
import ec.edu.monster.modelos.RespuestaMonedas;
import ec.edu.monster.modelos.RespuestaPago;
import ec.edu.monster.modelos.RespuestaPagos;
import ec.edu.monster.modelos.RespuestaRutas;
import ec.edu.monster.modelos.Respuesta;
import ec.edu.monster.modelos.RespuestaAutenticacion;
import ec.edu.monster.modelos.RespuestaCuentas;
import ec.edu.monster.modelos.RespuestaMovimientos;
import ec.edu.monster.modelos.RespuestaOperacion;
import ec.edu.monster.modelos.SolicitudDeposito;
import ec.edu.monster.modelos.SolicitudLogin;
import ec.edu.monster.modelos.SolicitudRetiro;
import ec.edu.monster.modelos.SolicitudTransferencia;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Proxy del servicio REST EurekaBank. Usa HttpURLConnection y Gson para funcionar igual
 * en la JVM (consola, escritorio, web) y en Android. Sirve para el servidor Java y el .NET.
 */
public class ServicioEurekaBankRest implements IServicioEurekaBank {

    public static final String URL_POR_DEFECTO = "http://localhost:9180/WS_EurekaBank_JAVA_RESTFUL_GR02/api/eurekabank";
    private static final int TIEMPO_ESPERA_MS = 60000;

    private final Gson gson = new com.google.gson.GsonBuilder()
            .registerTypeAdapter(Punto.class, (com.google.gson.JsonDeserializer<Punto>) (json, tipo, contexto) -> {
                Punto punto = new Punto();
                punto.latitud = json.getAsJsonArray().get(0).getAsDouble();
                punto.longitud = json.getAsJsonArray().get(1).getAsDouble();
                return punto;
            }).create();
    private String urlServidor = URL_POR_DEFECTO;
    private RespuestaAutenticacion sesion;

    @Override
    public String getUrlServidor() {
        return urlServidor;
    }

    /** Si solo se escribe la IP (cambia segun la red) se arma la direccion completa. */
    private static String completarUrl(String texto) {
        String valor = texto == null ? "" : texto.trim();
        return valor.isEmpty() || valor.contains("/") ? valor : URL_POR_DEFECTO.replace("localhost", valor);
    }

    @Override
    public void setUrlServidor(String url) {
        url = completarUrl(url);
        String limpia = url == null ? "" : url.trim();
        urlServidor = limpia.endsWith("/") ? limpia.substring(0, limpia.length() - 1) : limpia;
    }

    @Override
    public RespuestaAutenticacion getSesion() {
        return sesion;
    }

    @Override
    public RespuestaAutenticacion iniciarSesion(String usuario, String clave) throws ExcepcionServicio {
        sesion = null;
        SolicitudLogin solicitud = new SolicitudLogin();
        solicitud.setUsuario(usuario);
        solicitud.setClave(clave);
        sesion = enviar("POST", "/login", solicitud, RespuestaAutenticacion.class);
        return sesion;
    }

    @Override
    public void cerrarSesion() {
        sesion = null;
    }

    @Override
    public void restaurarSesion(RespuestaAutenticacion sesionGuardada) {
        sesion = sesionGuardada;
    }

    @Override
    public RespuestaCuentas listarCuentas() throws ExcepcionServicio {
        return enviar("GET", "/cuentas", null, RespuestaCuentas.class);
    }

    @Override
    public RespuestaMovimientos consultarMovimientos(String cuenta) throws ExcepcionServicio {
        try {
            String codigo = URLEncoder.encode(cuenta.trim(), "UTF-8");
            return enviar("GET", "/cuentas/" + codigo + "/movimientos", null, RespuestaMovimientos.class);
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public RespuestaOperacion depositar(String cuenta, BigDecimal importe) throws ExcepcionServicio {
        SolicitudDeposito solicitud = new SolicitudDeposito();
        solicitud.setCuenta(cuenta);
        solicitud.setImporte(importe);
        return enviar("POST", "/depositos", solicitud, RespuestaOperacion.class);
    }

    @Override
    public RespuestaOperacion retirar(String cuenta, String clave, BigDecimal importe) throws ExcepcionServicio {
        SolicitudRetiro solicitud = new SolicitudRetiro();
        solicitud.setCuenta(cuenta);
        solicitud.setClave(clave);
        solicitud.setImporte(importe);
        return enviar("POST", "/retiros", solicitud, RespuestaOperacion.class);
    }

    @Override
    public RespuestaOperacion transferir(String cuentaOrigen, String claveOrigen, String cuentaDestino, BigDecimal importe)
            throws ExcepcionServicio {
        SolicitudTransferencia solicitud = new SolicitudTransferencia();
        solicitud.setCuentaOrigen(cuentaOrigen);
        solicitud.setClaveOrigen(claveOrigen);
        solicitud.setCuentaDestino(cuentaDestino);
        solicitud.setImporte(importe);
        return enviar("POST", "/transferencias", solicitud, RespuestaOperacion.class);
    }

    // ------------------------------------------------------------------ funciones del Mashup

    @Override
    public RespuestaMonedas listarMonedas() throws ExcepcionServicio {
        return enviar("GET", "/conversion/monedas", null, RespuestaMonedas.class);
    }

    @Override
    public RespuestaConversion convertir(String de, String a, BigDecimal monto) throws ExcepcionServicio {
        return enviar("POST", "/conversion", mapa("de", de, "a", a, "monto", monto), RespuestaConversion.class);
    }

    @Override
    public RespuestaConversion convertirSaldo(String cuenta, String a) throws ExcepcionServicio {
        return enviar("GET", "/cuentas/" + codificar(cuenta) + "/conversion?a=" + codificar(a), null, RespuestaConversion.class);
    }

    @Override
    public RespuestaComercios listarComercios() throws ExcepcionServicio {
        return enviar("GET", "/comercios", null, RespuestaComercios.class);
    }

    @Override
    public RespuestaComercio identificarQr(String codigo) throws ExcepcionServicio {
        return enviar("GET", "/qr/" + codificar(codigo), null, RespuestaComercio.class);
    }

    @Override
    public RespuestaPago pagarConQr(String codigo, String cuentaOrigen, String claveOrigen, BigDecimal importe,
            String claveIdempotencia) throws ExcepcionServicio {
        return enviar("POST", "/pagos/qr", mapa("codigo", codigo, "cuentaOrigen", cuentaOrigen, "claveOrigen", claveOrigen,
                "importe", importe, "claveIdempotencia", claveIdempotencia), RespuestaPago.class);
    }

    @Override
    public RespuestaPagos listarPagos(String cuenta) throws ExcepcionServicio {
        String filtro = cuenta == null || cuenta.trim().isEmpty() ? "" : "?cuenta=" + codificar(cuenta);
        return enviar("GET", "/pagos" + filtro, null, RespuestaPagos.class);
    }

    @Override
    public RespuestaAgencias listarAgencias() throws ExcepcionServicio {
        return enviar("GET", "/agencias", null, RespuestaAgencias.class);
    }

    @Override
    public RespuestaRutas calcularRutas(String codigoAgencia, double latitud, double longitud) throws ExcepcionServicio {
        return enviar("GET", "/agencias/" + codificar(codigoAgencia) + "/rutas?latitud=" + latitud + "&longitud=" + longitud,
                null, RespuestaRutas.class);
    }

    @Override
    public byte[] imagenQr(String codigo) throws ExcepcionServicio {
        try {
            HttpURLConnection conexion = (HttpURLConnection) new URL(urlServidor + "/qr/" + codificar(codigo) + "/imagen").openConnection();
            conexion.setConnectTimeout(TIEMPO_ESPERA_MS);
            conexion.setReadTimeout(TIEMPO_ESPERA_MS);
            if (sesion != null) {
                conexion.setRequestProperty("Authorization", "Bearer " + sesion.getToken());
            }
            if (conexion.getResponseCode() != 200) {
                throw new ExcepcionServicio("QR-001", "No se pudo obtener la imagen del codigo QR");
            }
            try (InputStream flujo = conexion.getInputStream()) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] bloque = new byte[4096];
                int leidos;
                while ((leidos = flujo.read(bloque)) != -1) {
                    bytes.write(bloque, 0, leidos);
                }
                return bytes.toByteArray();
            }
        } catch (IOException e) {
            throw new ExcepcionServicio(ExcepcionServicio.SIN_CONEXION, "No se pudo conectar con el servidor " + urlServidor, e);
        }
    }

    private static String codificar(String texto) {
        try {
            return URLEncoder.encode(texto.trim(), "UTF-8").replace("+", "%20");
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static java.util.Map<String, Object> mapa(Object... pares) {
        java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) {
            m.put((String) pares[i], pares[i + 1]);
        }
        return m;
    }

    // ------------------------------------------------------------------ comunicacion

    private <T extends Respuesta> T enviar(String metodo, String ruta, Object cuerpo, Class<T> tipo) throws ExcepcionServicio {
        HttpURLConnection conexion = null;
        String texto;
        int estadoHttp;
        try {
            conexion = (HttpURLConnection) new URL(urlServidor + ruta).openConnection();
            conexion.setRequestMethod(metodo);
            conexion.setConnectTimeout(TIEMPO_ESPERA_MS);
            conexion.setReadTimeout(TIEMPO_ESPERA_MS);
            conexion.setRequestProperty("Accept", "application/json");
            if (sesion != null) {
                conexion.setRequestProperty("Authorization", "Bearer " + sesion.getToken());
            }
            if (cuerpo != null) {
                conexion.setDoOutput(true);
                conexion.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream salida = conexion.getOutputStream()) {
                    salida.write(gson.toJson(cuerpo).getBytes(StandardCharsets.UTF_8));
                }
            }
            estadoHttp = conexion.getResponseCode();
            InputStream entrada = estadoHttp >= 400 ? conexion.getErrorStream() : conexion.getInputStream();
            texto = entrada == null ? "" : leer(entrada);
        } catch (IOException | IllegalArgumentException e) {
            throw new ExcepcionServicio(ExcepcionServicio.SIN_CONEXION, "No se pudo conectar con el servidor " + urlServidor, e);
        } finally {
            if (conexion != null) {
                conexion.disconnect();
            }
        }

        T respuesta;
        try {
            respuesta = gson.fromJson(texto, tipo);
        } catch (JsonParseException e) {
            throw new ExcepcionServicio(ExcepcionServicio.SIN_CONEXION,
                    "El servidor respondio HTTP " + estadoHttp + " sin el formato esperado. Revise la URL.", e);
        }
        if (respuesta == null || !"OK".equals(respuesta.getEstado())) {
            String codigo = respuesta == null || respuesta.getCodigo() == null ? "SRV-001" : respuesta.getCodigo();
            if ("AUTH-001".equals(codigo) || "AUTH-002".equals(codigo)) {
                sesion = null;
            }
            String mensaje = respuesta == null || respuesta.getMensaje() == null
                    ? "Respuesta vacia del servidor (HTTP " + estadoHttp + ")" : respuesta.getMensaje();
            throw new ExcepcionServicio(codigo, mensaje);
        }
        return respuesta;
    }

    private static String leer(InputStream entrada) throws IOException {
        try (InputStream flujo = entrada) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] bloque = new byte[4096];
            int leidos;
            while ((leidos = flujo.read(bloque)) != -1) {
                bytes.write(bloque, 0, leidos);
            }
            return bytes.toString("UTF-8");
        }
    }
}
