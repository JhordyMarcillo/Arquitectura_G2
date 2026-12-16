package ec.edu.monster.consola;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import ec.edu.monster.comun.Api;
import ec.edu.monster.comun.Formato;
import ec.edu.monster.comun.Lugares;
import ec.edu.monster.comun.Lugares.Lugar;
import ec.edu.monster.comun.Modelos.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/** Cliente de consola del servicio REST. */
public final class Consola {
    private static final PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
    private static final BufferedReader in = new BufferedReader(new InputStreamReader(System.in,
        System.console() != null ? System.console().charset() : Charset.defaultCharset()));
    private static final String ORO = "\u001b[33m", VERDE = "\u001b[32m", GRIS = "\u001b[90m", FIN = "\u001b[0m";
    private static Api api;
    private static Sesion s;
    private static List<ItemCompra> carrito = new ArrayList<>();

    private static void titulo(String t) {
        out.printf("%n%s╔%s╗%n║ %-60s ║%n╚%s╝%s%n", ORO, "═".repeat(62), t, "═".repeat(62), FIN);
    }
    private static String leer(String etiqueta) {
        out.print(etiqueta + ": ");
        try {
            String l = in.readLine();
            if (l == null) System.exit(0);
            return l.trim();
        } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
    }
    private static int numero(String texto, int porDefecto) {
        try { return Integer.parseInt(texto.trim()); } catch (NumberFormatException e) { return porDefecto; }
    }

    public static void main(String[] args) {
        api = new Api(args.length > 0 ? args[0] : leer("Servidor (IP, Enter = localhost)"));
        while (true) {
            try {
                if (s == null) {
                    titulo("TICKET PREMIUM MONSTER - Mundial de Fútbol 2030");
                    Sesion r = api.ingresar(leer("Correo"), leer("Clave"));
                    if (r.ok) s = r; else out.println(r.mensaje);
                    continue;
                }
                titulo(s.nombre + "   |   carrito: " + carrito.size());
                out.println("1 Partidos y compra  2 Carrito y pago  3 Mis compras  4 Mapa de un partido  5 Cómo llegar al estadio  6 Rutas a otro punto  7 Cerrar sesión  0 Salir");
                switch (leer("Opción")) {
                    case "1" -> elegir();
                    case "2" -> pagar();
                    case "3" -> compras();
                    case "4" -> mapa(pedirPartido().codigo);
                    case "5" -> rutas(true);
                    case "6" -> rutas(false);
                    case "7" -> { s = null; api.token = null; carrito = new ArrayList<>(); }
                    case "0" -> { return; }
                    default -> { }
                }
            } catch (Api.Error e) {
                out.println(e.getMessage());
                if (e.getMessage().contains("Sesion")) s = null;
            }
        }
    }

    private static Partido pedirPartido() {
        List<Partido> lista = api.partidos();
        titulo("CATÁLOGO DE PARTIDOS");
        for (int i = 0; i < lista.size(); i++) {
            Partido p = lista.get(i);
            out.printf("%3d. %s  %-14s %-40s %s%n", i + 1, p.fecha(), p.grupo, p.local + " vs " + p.visitante, p.estadio);
        }
        return lista.get(Math.max(1, Math.min(lista.size(), numero(leer("Número de partido"), 1))) - 1);
    }

    private static final Comparator<Asiento> ORDEN = Comparator.comparing((Asiento a) -> a.localidadCodigo).thenComparing(a -> a.fila).thenComparingInt(a -> a.numero);
    private static boolean enCarrito(String asiento) { return carrito.stream().anyMatch(c -> c.asientoCodigo.equals(asiento)); }

    // Mapa de texto: . libre, * en su carrito, X comprado
    private static void mapa(String partido) {
        List<Asiento> asientos = api.asientos(partido);
        asientos.sort(ORDEN);
        String zona = null, fila = null;
        for (Asiento a : asientos) {
            if (!a.localidadCodigo.equals(zona)) {
                zona = a.localidadCodigo; fila = null;
                out.printf("%n%n[%c] %s  $%s", zona.charAt(zona.length() - 1), a.localidad, Formato.dinero(a.precio));
            }
            if (!a.fila.equals(fila)) { fila = a.fila; out.print("\n  " + fila + "  "); }
            out.print(!a.libre() ? GRIS + " X" + FIN : enCarrito(a.codigo) ? ORO + " *" + FIN : VERDE + " ." + FIN);
        }
        out.println();
        for (Asiento a : asientos) if (a.factura != null) out.printf("  %s %s: %s (compró %s, %s)%n", a.localidad, a.nombreCorto(), a.ocupante, a.comprador, a.factura);
    }

    private static void elegir() {
        Partido p = pedirPartido();
        while (true) {
            mapa(p.codigo);
            out.println("\nLocalidades: 1 Palco Norte, 2 Palco Sur, 3 Tribuna, 4 General Norte, 5 General Sur");
            String loc = leer("Localidad (Enter = terminar este partido)");
            if (loc.isEmpty()) return;
            int cuantas = numero(leer("Cuántas entradas"), 0);
            if (cuantas < 1) continue;
            List<Asiento> libres = api.asientos(p.codigo).stream().filter(a -> a.libre() && a.localidadCodigo.endsWith("-" + loc) && !enCarrito(a.codigo)).sorted(ORDEN).limit(cuantas).toList();
            for (Asiento a : libres) {
                out.println("Asiento " + a.localidad + " " + a.nombreCorto());
                ItemCompra i = new ItemCompra();
                i.partidoCodigo = p.codigo; i.asientoCodigo = a.codigo; i.nombre = leer("  Nombre de quien ocupa"); i.apellido = leer("  Apellido"); i.documento = "";
                carrito.add(i);
            }
        }
    }

    private static void pagar() {
        Set<String> libres = new HashSet<>();
        carrito.stream().map(i -> i.partidoCodigo).distinct().forEach(p -> api.asientos(p).stream().filter(Asiento::libre).forEach(a -> libres.add(a.codigo)));
        int antes = carrito.size();
        carrito.removeIf(i -> !libres.contains(i.asientoCodigo));
        if (carrito.size() < antes) out.println("Se quitaron " + (antes - carrito.size()) + " asiento(s) ya comprados.");
        if (carrito.isEmpty()) { out.println("Carrito vacío."); return; }
        for (ItemCompra i : carrito) out.println("  " + i.partidoCodigo + " " + i.asientoCodigo + " - " + i.nombre + " " + i.apellido);
        String op = leer("1 Efectivo (12% desc.)  2 Crédito directo  3 Vaciar carrito  Enter volver");
        if (op.equals("3")) { carrito = new ArrayList<>(); return; }
        if (!op.equals("1") && !op.equals("2")) return;
        String forma = op.equals("1") ? "EFECTIVO" : "CREDITO";
        Totales t = api.cotizar(carrito, forma);
        out.println("Subtotal " + Formato.dinero(t.subtotal) + "  Descuento " + Formato.dinero(t.descuento) + "  IVA " + Formato.dinero(t.iva) + "  TOTAL " + Formato.dinero(t.total));
        int plazo = op.equals("2") ? numero(leer("Plazo en meses (3 a 18)"), 0) : 0;
        if (!leer("Confirmar compra (s/n)").equalsIgnoreCase("s")) return;
        ResultadoCompra r = api.comprar(carrito, forma, plazo);
        out.println(r.mensaje);
        if (!r.ok) return;
        carrito = new ArrayList<>();
        if (r.codigoQr != null) cobrar(r.factura.numero);
        amortizacion(r.factura);
    }

    private static void amortizacion(Factura f) {
        if (f.creditoCodigo == 0) return;
        out.println("# Cuota | Valor    | Interés | Capital  | Saldo");
        for (Cuota q : api.amortizacion(f.creditoCodigo))
            out.printf("%7d | %8s | %7s | %8s | %8s%n", q.numero, Formato.dinero(q.valor), Formato.dinero(q.interes), Formato.dinero(q.capital), Formato.dinero(q.saldo));
    }

    private static void compras() {
        List<Factura> lista = api.misCompras();
        if (lista.isEmpty()) { out.println("Sin compras."); return; }
        titulo("MIS COMPRAS");
        out.printf("%3s  %-24s%-40s%-10s%-11s%9s%n", "#", "Factura", "Partido", "Forma", "Estado", "Total");
        for (int i = 0; i < lista.size(); i++) {
            Factura f = lista.get(i);
            String partidos = f.lineas.stream().map(l -> l.partido).distinct().collect(Collectors.joining(", "));
            out.printf("%3d. %-24s%-40s%-10s%-11s%9s%n", i + 1, f.numero, partidos, f.formaPago, f.estado, Formato.dinero(f.totales.total));
        }
        int n = numero(leer("Ver factura (Enter = volver)"), 0);
        if (n < 1 || n > lista.size()) return;
        Factura f = lista.get(n - 1);
        out.println("\n" + f.cliente + " compró - " + f.numero);
        f.lineas.stream().collect(Collectors.groupingBy(l -> l.partido + " / " + l.localidad, LinkedHashMap::new, Collectors.toList()))
            .forEach((grupo, lineas) -> out.println("  " + grupo + " (" + lineas.size() + "): " + lineas.stream().map(l -> l.asiento + " " + l.ocupante).collect(Collectors.joining(" | "))));
        amortizacion(f);
        String moneda = leer("Convertir el total a (EUR, GBP, MXN... Enter = no)");
        if (!moneda.isEmpty()) out.println(api.convertir(f.totales.total, moneda).mensaje);
        if (f.estado.equals("PENDIENTE")) cobrar(f.numero);
    }

    // QR en la terminal (y como PNG) que abre la caja en el celular
    private static void cobrar(String factura) {
        String enlace = api.enlacePago(factura);
        try {
            BitMatrix m = new QRCodeWriter().encode(enlace, BarcodeFormat.QR_CODE, 0, 0, Map.of(EncodeHintType.MARGIN, 2));
            for (int y = 0; y < m.getHeight(); y += 2) {
                StringBuilder l = new StringBuilder("\u001b[30;107m");
                for (int x = 0; x < m.getWidth(); x++) {
                    boolean a = m.get(x, y), b = y + 1 < m.getHeight() && m.get(x, y + 1);
                    l.append(a && b ? '█' : a ? '▀' : b ? '▄' : ' ');
                }
                out.println(l + FIN);
            }
            Path png = Path.of(factura + "_QR.png").toAbsolutePath();
            Files.write(png, api.qr(factura));
            out.println("Escanee el QR con el celular (misma red) y confirme en la caja.\nImagen: " + png + "\nSin celular abra: " + enlace);
        } catch (com.google.zxing.WriterException | IOException e) { out.println("Abra: " + enlace); }
        leer("Presione Enter después de pagar");
        api.misCompras().stream().filter(f -> f.numero.equals(factura)).forEach(f -> out.println("Estado: " + f.estado));
    }

    private static Lugar pedirLugar(String etiqueta, List<Lugar> lugares) {
        String t = leer(etiqueta + " (número de la lista o latitud,longitud)");
        String[] v = t.split(",");
        if (v.length == 2) {
            try { return new Lugar(t, Double.parseDouble(v[0].trim()), Double.parseDouble(v[1].trim()), false); }
            catch (NumberFormatException ignorada) { }
        }
        return lugares.get(Math.max(1, Math.min(lugares.size(), numero(t, 1))) - 1);
    }

    private static void rutas(boolean alEstadio) {
        Partido partido = alEstadio ? pedirPartido() : null;
        List<Lugar> lugares = Lugares.todos(api.partidos());
        for (int i = 0; i < lugares.size(); i++) out.printf("%3d. %s%n", i + 1, lugares.get(i));
        Lugar origen = pedirLugar("Partida", lugares);
        Lugar destino = alEstadio ? Lugares.estadio(partido) : pedirLugar("Destino", lugares);
        List<Ruta> rutas = api.rutas(origen.latitud, origen.longitud, destino.latitud, destino.longitud);
        if (rutas.isEmpty()) out.println("No hay camino por carretera entre esos puntos.");
        for (Ruta r : rutas) {
            out.println(r);
            if (r.numero == 1) r.indicaciones.forEach(i -> out.println("   - " + i));
        }
    }
}
