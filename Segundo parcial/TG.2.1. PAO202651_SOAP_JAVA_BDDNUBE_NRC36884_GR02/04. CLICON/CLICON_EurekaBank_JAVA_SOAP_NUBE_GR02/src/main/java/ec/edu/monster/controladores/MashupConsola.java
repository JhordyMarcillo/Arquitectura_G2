package ec.edu.monster.controladores;

import ec.edu.monster.modelos.DatosAgencia;
import ec.edu.monster.modelos.DatosComercio;
import ec.edu.monster.modelos.DatosPago;
import ec.edu.monster.modelos.DatosRuta;
import ec.edu.monster.modelos.ExcepcionServicio;
import ec.edu.monster.modelos.Punto;
import ec.edu.monster.modelos.RespuestaConversion;
import ec.edu.monster.modelos.RespuestaPago;
import ec.edu.monster.modelos.RespuestaRutas;
import ec.edu.monster.servicios.IServicioEurekaBank;
import ec.edu.monster.utilidades.Formato;
import ec.edu.monster.vistas.VistaConsola;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** Opciones del Mashup en la consola: conversion, pago con QR, historial y agencias con rutas. */
public class MashupConsola {

    @FunctionalInterface
    public interface Lector {
        String leer(String etiqueta) throws IOException;
    }

    private final IServicioEurekaBank servicio;
    private final Lector lector;

    public MashupConsola(IServicioEurekaBank servicio, Lector lector) {
        this.servicio = servicio;
        this.lector = lector;
    }

    public void convertirImporte() throws IOException, ExcepcionServicio {
        linea("Monedas: " + String.join(", ", servicio.listarMonedas().monedas));
        String de = lector.leer("Moneda de origen:").toUpperCase();
        String a = lector.leer("Moneda de destino:").toUpperCase();
        mostrar(servicio.convertir(de, a, importe()));
    }

    public void convertirSaldo() throws IOException, ExcepcionServicio {
        String cuenta = lector.leer("Numero de cuenta:");
        linea("Monedas: " + String.join(", ", servicio.listarMonedas().monedas));
        mostrar(servicio.convertirSaldo(cuenta, lector.leer("Convertir el saldo a:").toUpperCase()));
    }

    public void pagarConQr() throws IOException, ExcepcionServicio {
        List<DatosComercio> comercios = servicio.listarComercios().comercios;
        for (int i = 0; i < comercios.size(); i++) {
            VistaConsola.opcion(i + 1, comercios.get(i).nombre + " (cobra en " + comercios.get(i).moneda + ")");
        }
        String eleccion = lector.leer("Numero de comercio, o pegue el codigo del QR:");
        String codigo = eleccion;
        if (eleccion.matches("\\d{1,2}") && Integer.parseInt(eleccion) >= 1 && Integer.parseInt(eleccion) <= comercios.size()) {
            DatosComercio elegido = comercios.get(Integer.parseInt(eleccion) - 1);
            codigo = elegido.contenido;
            if (lector.leer("¿Guardar la imagen del QR como PNG? (s/n):").equalsIgnoreCase("s")) {
                Path ruta = Path.of("QR_" + elegido.codigo + ".png").toAbsolutePath();
                Files.write(ruta, servicio.imagenQr(elegido.token));
                linea("QR guardado en " + ruta);
            }
        }
        DatosComercio comercio = servicio.identificarQr(codigo).comercio;
        linea("Comercio: " + comercio.nombre + " (cobra en " + comercio.moneda + ")");
        String cuenta = lector.leer("Cuenta de origen:");
        String clave = lector.leer("Clave de la cuenta:");
        BigDecimal valor = importe();
        if (!lector.leer("¿Confirma el pago de " + valor + " a " + comercio.nombre + "? (s/n):").equalsIgnoreCase("s")) {
            return;
        }
        RespuestaPago r = servicio.pagarConQr(codigo, cuenta, clave, valor, UUID.randomUUID().toString());
        VistaConsola.exitoSimple(r.getMensaje());
        linea("Referencia: " + r.pago.referencia);
        linea("Importe:    " + r.pago.importe + " " + r.pago.moneda);
        linea("Nuevo saldo: " + r.saldo);
    }

    public void historial() throws IOException, ExcepcionServicio {
        List<DatosPago> pagos = servicio.listarPagos(lector.leer("Cuenta (Enter para todas):")).pagos;
        if (pagos.isEmpty()) {
            linea("Todavia no hay pagos con QR.");
        }
        for (DatosPago p : pagos) {
            linea(String.format("%-24s %-19s %-24s %s %10s %s", p.referencia, p.fecha, p.comercio, p.cuentaOrigen, p.importe, p.moneda));
        }
    }

    public void agencias() throws ExcepcionServicio {
        for (DatosAgencia a : servicio.listarAgencias().agencias) {
            linea(a.codigo + "  " + a.nombre + " - " + a.direccion + " | " + a.telefono + " | " + a.horario);
        }
    }

    public void rutas() throws IOException, ExcepcionServicio {
        agencias();
        String codigo = lector.leer("Codigo de la agencia (o X para otro destino):").toUpperCase();
        if (codigo.equals("X")) {
            try {
                double la = Double.parseDouble(lector.leer("Latitud de llegada (ej. -0.1807):"));
                double lo = Double.parseDouble(lector.leer("Longitud de llegada (ej. -78.4678):"));
                codigo = String.format(java.util.Locale.ROOT, "PUNTO:%.6f,%.6f", la, lo);
            } catch (NumberFormatException e) {
                linea("Coordenadas no validas.");
                return;
            }
        }
        VistaConsola.opcion(1, "Plaza Grande (centro de Quito)");
        VistaConsola.opcion(2, "Parque La Carolina");
        VistaConsola.opcion(3, "Terminal Quitumbe");
        VistaConsola.opcion(4, "Otras coordenadas");
        String punto = lector.leer("Punto de partida:");
        double latitud = punto.equals("2") ? -0.1807 : punto.equals("3") ? -0.2950 : -0.2201;
        double longitud = punto.equals("2") ? -78.4840 : punto.equals("3") ? -78.5560 : -78.5123;
        if (punto.equals("4")) {
            try {
                latitud = Double.parseDouble(lector.leer("Latitud (ej. -0.2105):"));
                longitud = Double.parseDouble(lector.leer("Longitud (ej. -78.4912):"));
            } catch (NumberFormatException e) {
                linea("Coordenadas no validas.");
                return;
            }
        }
        RespuestaRutas r = servicio.calcularRutas(codigo, latitud, longitud);
        for (DatosRuta ruta : r.rutas) {
            linea("Ruta " + ruta.numero + ": " + ruta.distanciaTexto() + ", " + ruta.duracionTexto()
                    + (ruta.masRapida ? "  [MAS RAPIDA]" : "") + (ruta.masCorta ? "  [MAS CORTA]" : ""));
        }
        boolean corta = lector.leer("¿Ver la mas (r)apida o la mas (c)orta?").equalsIgnoreCase("c");
        DatosRuta elegida = r.rutas.stream().filter(x -> corta ? x.masCorta : x.masRapida).findFirst().orElse(r.rutas.get(0));
        dibujar(r, elegida);
        int n = 1;
        for (String paso : elegida.indicaciones) {
            linea(String.format("%2d. %s", n++, paso));
        }
        seguirRecorrido(elegida);
    }

    /** La consola no tiene GPS: se escribe la posicion actual y se informa cuanto falta por la ruta. */
    private void seguirRecorrido(DatosRuta ruta) throws IOException {
        while (ruta.trazado.size() > 1) {
            String texto = lector.leer("Posicion actual latitud,longitud (Enter para salir):").trim();
            if (texto.isEmpty()) {
                return;
            }
            try {
                String[] p = texto.split(",");
                linea(faltante(ruta, Double.parseDouble(p[0].trim()), Double.parseDouble(p[1].trim())));
            } catch (RuntimeException e) {
                linea("Escriba dos numeros separados por coma, por ejemplo -0.2000,-78.4900");
            }
        }
    }

    private String faltante(DatosRuta ruta, double lat, double lon) {
        java.util.List<Punto> t = ruta.trazado;
        int cerca = 0;
        for (int i = 1; i < t.size(); i++) {
            if (metros(lat, lon, t.get(i)) < metros(lat, lon, t.get(cerca))) {
                cerca = i;
            }
        }
        Punto fin = t.get(t.size() - 1);
        if (metros(lat, lon, fin) < 40) {
            return "Ha llegado a su destino.";
        }
        double resto = metros(lat, lon, t.get(cerca));
        for (int i = cerca; i + 1 < t.size(); i++) {
            resto += metros(t.get(i).latitud, t.get(i).longitud, t.get(i + 1));
        }
        double min = ruta.distanciaMetros > 0 ? ruta.duracionSegundos * resto / ruta.distanciaMetros / 60 : 0;
        return "Faltan " + (resto >= 1000 ? String.format("%.1f km", resto / 1000) : Math.round(resto) + " m")
                + " (aprox. " + Math.round(min) + " min)";
    }

    private static double metros(double lat, double lon, Punto p) {
        double x = Math.toRadians(p.longitud - lon) * Math.cos(Math.toRadians((lat + p.latitud) / 2));
        double y = Math.toRadians(p.latitud - lat);
        return Math.sqrt(x * x + y * y) * 6371000;
    }

    /** Mapa de texto: O = partida, A = agencia, * = recorrido. */
    private void dibujar(RespuestaRutas r, DatosRuta ruta) {
        int ancho = 64;
        int alto = 20;
        double minLat = ruta.trazado.stream().mapToDouble(p -> p.latitud).min().orElse(0);
        double maxLat = ruta.trazado.stream().mapToDouble(p -> p.latitud).max().orElse(0);
        double minLon = ruta.trazado.stream().mapToDouble(p -> p.longitud).min().orElse(0);
        double maxLon = ruta.trazado.stream().mapToDouble(p -> p.longitud).max().orElse(0);
        char[][] mapa = new char[alto][ancho];
        for (char[] fila : mapa) {
            Arrays.fill(fila, ' ');
        }
        double dx = Math.max(maxLon - minLon, 1e-6);
        double dy = Math.max(maxLat - minLat, 1e-6);
        for (Punto p : ruta.trazado) {
            mapa[(int) Math.round((maxLat - p.latitud) / dy * (alto - 1))][(int) Math.round((p.longitud - minLon) / dx * (ancho - 1))] = '*';
        }
        Punto inicio = ruta.trazado.get(0);
        Punto fin = ruta.trazado.get(ruta.trazado.size() - 1);
        mapa[(int) Math.round((maxLat - inicio.latitud) / dy * (alto - 1))][(int) Math.round((inicio.longitud - minLon) / dx * (ancho - 1))] = 'O';
        mapa[(int) Math.round((maxLat - fin.latitud) / dy * (alto - 1))][(int) Math.round((fin.longitud - minLon) / dx * (ancho - 1))] = 'A';
        linea("+" + "-".repeat(ancho) + "+");
        for (char[] fila : mapa) {
            linea("|" + new String(fila) + "|");
        }
        linea("+" + "-".repeat(ancho) + "+  O = partida   A = " + r.agencia.nombre);
    }

    private void mostrar(RespuestaConversion r) {
        VistaConsola.exitoSimple(r.monto + " " + r.de + " = " + r.resultado + " " + r.a);
        linea("Tasa: 1 " + r.de + " = " + r.tasa + " " + r.a + "  (" + r.fecha + ", Frankfurter)");
    }

    private BigDecimal importe() throws IOException {
        while (true) {
            BigDecimal valor = Formato.leerImporte(lector.leer("Importe:"));
            if (valor != null) {
                return valor;
            }
            linea("Ingrese un importe mayor a cero (ej. 150.50).");
        }
    }

    private static void linea(String texto) {
        VistaConsola.informacion(texto);
    }
}
