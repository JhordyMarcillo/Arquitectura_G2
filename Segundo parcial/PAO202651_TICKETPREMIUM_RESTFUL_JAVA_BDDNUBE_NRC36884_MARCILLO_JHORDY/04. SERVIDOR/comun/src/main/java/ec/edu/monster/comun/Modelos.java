package ec.edu.monster.comun;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Objetos que viajan en JSON. Las fechas van como texto ISO (2030-06-24T14:00). */
public final class Modelos {
    public static class Partido {
        public String codigo, local, visitante, fechaHora, estadioCodigo, estadio, ciudad, grupo;
        public double latitud, longitud;
        public String fecha() { return Formato.fecha(fechaHora); }
        @Override public String toString() { return codigo + "  " + grupo + "  " + local + " vs " + visitante + "  " + fecha() + "  " + estadio; }
    }
    public static class Localidad {
        public String codigo, descripcion; public BigDecimal precio; public int disponibles;
        @Override public String toString() { return descripcion + "  $" + Formato.dinero(precio) + "  (" + disponibles + " libres)"; }
    }
    public static class Asiento {
        public String codigo, localidadCodigo, fila, estado, localidad, ocupante, comprador, factura; public int numero; public BigDecimal precio;
        public boolean libre() { return "LIBRE".equals(estado); }
        public String nombreCorto() { return fila + numero; }
    }
    public static class ItemCompra { public String partidoCodigo, asientoCodigo, documento, nombre, apellido; }
    public static class Totales { public BigDecimal subtotal, descuento, iva, total; }
    public static class LineaFactura { public String partido, partidoCodigo, localidad, asiento, ocupante; public BigDecimal precio; }
    public static class Factura {
        public String numero, fecha, cliente, formaPago, estado; public int creditoCodigo;
        public Totales totales = new Totales(); public List<LineaFactura> lineas = new ArrayList<>();
    }
    public static class Cuota { public int numero; public BigDecimal valor, interes, capital, saldo; public String fechaPago; }
    public static class Resultado {
        public boolean ok; public String mensaje = "";
        public Resultado() { }
        public Resultado(boolean ok, String mensaje) { this.ok = ok; this.mensaje = mensaje; }
    }
    public static class ResultadoCompra extends Resultado { public Factura factura; public String codigoQr; }
    public static class Evaluacion extends Resultado { public BigDecimal montoMaximo; }
    public static class ResultadoCredito extends Resultado { public int creditoCodigo; public List<Cuota> cuotas = new ArrayList<>(); }
    public static class Sesion extends Resultado { public String token, cedula, nombre, rol; public boolean admin() { return "ADMIN".equals(rol); } }
    public static class ResumenVenta { public String localidad; public int vendidos; public BigDecimal total; }
    public static class Tabla { public List<String> columnas = new ArrayList<>(); public List<List<String>> filas = new ArrayList<>(); }
    public static class Conversion extends Resultado { public BigDecimal convertido, tasa; public String fecha; }
    public static class Ruta {
        public int numero; public double distanciaKm, minutos;
        public List<String> indicaciones = new ArrayList<>(); public List<Double> trazado = new ArrayList<>(); // lat,lon,lat,lon...
        @Override public String toString() { return String.format("Ruta %d: %.1f km, %.0f min", numero, distanciaKm, minutos); }
    }
    public static class Compra { public List<ItemCompra> items; public String formaPago; public int plazoMeses; }
    public static class Credito { public String cedula; public BigDecimal monto; public int plazoMeses; }
    public static class Reserva { public String localidad; public List<String> asientos; }
    public static class Puntos { public double latOrigen, lonOrigen, latDestino, lonDestino; }
    public static class Clave { public String email, clave; }
}
