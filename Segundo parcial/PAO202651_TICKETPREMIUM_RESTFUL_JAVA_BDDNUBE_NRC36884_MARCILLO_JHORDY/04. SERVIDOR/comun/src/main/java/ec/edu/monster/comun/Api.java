package ec.edu.monster.comun;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ec.edu.monster.comun.Modelos.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Cliente REST de TicketPremium (lo usan los cuatro clientes). */
public class Api {
    public static class Error extends RuntimeException { public Error(String m) { super(m); } }
    private static final Gson GSON = new Gson();
    private final String base;
    public String token;

    /** Acepta solo la IP o una URL completa. */
    public Api(String servidor) {
        String s = servidor == null || servidor.trim().isEmpty() ? "localhost" : servidor.trim();
        base = s.startsWith("http") ? s : "http://" + s + ":5600/ticketpremium/api";
    }

    private byte[] enviar(String metodo, String ruta, Object cuerpo) {
        try {
            HttpURLConnection c = (HttpURLConnection) URI.create(base + ruta).toURL().openConnection();
            c.setRequestMethod(metodo); c.setConnectTimeout(8000); c.setReadTimeout(60000);
            if (token != null) c.setRequestProperty("Authorization", "Bearer " + token);
            if (cuerpo != null) {
                c.setDoOutput(true); c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                c.getOutputStream().write(GSON.toJson(cuerpo).getBytes(StandardCharsets.UTF_8));
            }
            int estado = c.getResponseCode();
            byte[] datos = leer(estado < 400 ? c.getInputStream() : c.getErrorStream());
            if (estado >= 400) {
                String m = "Error " + estado;
                try { Resultado r = GSON.fromJson(new String(datos, StandardCharsets.UTF_8), Resultado.class); if (r != null && r.mensaje != null && !r.mensaje.isEmpty()) m = r.mensaje; } catch (RuntimeException ignorada) { }
                throw new Error(m);
            }
            return datos;
        } catch (IOException e) { throw new Error("No se pudo conectar con el servidor: " + e.getMessage()); }
    }
    private static byte[] leer(InputStream in) throws IOException {
        if (in == null) return new byte[0];
        try (in) { ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[8192]; for (int n; (n = in.read(b)) > 0;) o.write(b, 0, n); return o.toByteArray(); }
    }
    private <T> T pedir(Type tipo, String metodo, String ruta, Object cuerpo) { return GSON.fromJson(new String(enviar(metodo, ruta, cuerpo), StandardCharsets.UTF_8), tipo); }
    private <T> T get(Type tipo, String ruta) { return pedir(tipo, "GET", ruta, null); }
    private static <T> Type lista(Class<T> c) { return TypeToken.getParameterized(List.class, c).getType(); }
    private static String u(String s) {
        try { return URLEncoder.encode(s, "UTF-8").replace("+", "%20"); } catch (java.io.UnsupportedEncodingException e) { throw new IllegalStateException(e); }
    }

    public Sesion ingresar(String email, String clave) {
        Clave k = new Clave(); k.email = email; k.clave = clave;
        Sesion s = pedir(Sesion.class, "POST", "/sesiones", k);
        if (s.ok) token = s.token;
        return s;
    }
    public List<Partido> partidos() { return get(lista(Partido.class), "/partidos"); }
    public List<Localidad> localidades(String p) { return get(lista(Localidad.class), "/partidos/" + u(p) + "/localidades"); }
    public List<Asiento> asientos(String p) { return get(lista(Asiento.class), "/partidos/" + u(p) + "/asientos"); }
    public Totales cotizar(List<ItemCompra> items, String forma) { return pedir(Totales.class, "POST", "/cotizaciones", compra(items, forma, 0)); }
    public ResultadoCompra comprar(List<ItemCompra> items, String forma, int plazo) { return pedir(ResultadoCompra.class, "POST", "/compras", compra(items, forma, plazo)); }
    private static Compra compra(List<ItemCompra> items, String forma, int plazo) { Compra c = new Compra(); c.items = items; c.formaPago = forma; c.plazoMeses = plazo; return c; }
    public List<Factura> misCompras() { return get(lista(Factura.class), "/compras"); }
    public byte[] qr(String factura) { return enviar("GET", "/compras/" + u(factura) + "/qr", null); }
    public String enlacePago(String factura) { Resultado r = get(Resultado.class, "/compras/" + u(factura) + "/enlace"); return r.mensaje; }
    public Factura facturaPorQr(String factura, String codigo) { return get(Factura.class, "/pagos/" + u(factura) + "?codigo=" + u(codigo)); }
    public Resultado confirmarPago(String factura, String codigo) { return pedir(Resultado.class, "POST", "/pagos/" + u(factura) + "?codigo=" + u(codigo), null); }
    public List<Cuota> amortizacion(int credito) { return get(lista(Cuota.class), "/creditos/" + credito + "/amortizacion"); }
    public List<ResumenVenta> resumenVentas(String partido) { return get(lista(ResumenVenta.class), "/reportes/ventas/" + u(partido)); }
    public List<String> tablas() { return get(lista(String.class), "/tablas"); }
    public Tabla tabla(String t) { return get(Tabla.class, "/tablas/" + u(t)); }
    public Resultado guardar(String t, List<String> valores, boolean nuevo) { return pedir(Resultado.class, nuevo ? "POST" : "PUT", "/tablas/" + u(t), valores); }
    public Resultado eliminar(String t, String clave) { return pedir(Resultado.class, "DELETE", "/tablas/" + u(t) + "/" + u(clave), null); }
    public Conversion convertir(BigDecimal monto, String moneda) { return get(Conversion.class, "/monedas?monto=" + monto + "&moneda=" + u(moneda)); }
    public List<Ruta> rutas(double lat1, double lon1, double lat2, double lon2) {
        Puntos p = new Puntos(); p.latOrigen = lat1; p.lonOrigen = lon1; p.latDestino = lat2; p.lonDestino = lon2;
        return pedir(lista(Ruta.class), "POST", "/rutas", p);
    }
}
