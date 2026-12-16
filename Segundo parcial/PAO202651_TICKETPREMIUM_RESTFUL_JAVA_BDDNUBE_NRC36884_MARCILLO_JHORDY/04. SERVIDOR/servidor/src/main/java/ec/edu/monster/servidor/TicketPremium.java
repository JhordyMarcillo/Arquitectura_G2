package ec.edu.monster.servidor;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import ec.edu.monster.comun.Formato;
import ec.edu.monster.comun.Grupos;
import ec.edu.monster.comun.Modelos.*;
import jakarta.ws.rs.*;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.mindrot.jbcrypt.BCrypt;

/** Servicio principal de venta de entradas. */
@Path("/") @Produces("application/json") @Consumes("application/json")
public class TicketPremium {
    @HeaderParam("Authorization") String autorizacion;

    private static final String FED = Config.valor("URL_FEDERACION", "http://localhost:5601/federacion/api");
    private static final String BANCO = Config.valor("URL_BANCO", "http://localhost:5602/banco/api");
    private static Bd base() { return new Bd("ticketpremium_db"); }
    private Sesion sesion() { return Sesiones.exigir(autorizacion); }
    private void admin() {
        if (!sesion().admin()) throw new Fallo(403, "Solo el administrador puede hacer esto.");
    }
    private static <T> List<T> deFederacion(String ruta, TypeToken<List<T>> tipo) {
        return Remoto.pedir(tipo.getType(), "GET", FED + ruta, null);
    }
    private static List<Asiento> asientosFederacion(String partido) {
        return deFederacion("/partidos/" + partido + "/asientos", new TypeToken<List<Asiento>>() { });
    }

    @POST @Path("sesiones")
    public Sesion ingresar(Clave k) {
        try (Bd db = base()) {
            Sesion s = new Sesion();
            String[] c = db.uno("SELECT Cedula, CONCAT(Nombre,' ',Apellido), Rol, PasswordHash FROM Clientes WHERE Email = ?",
                r -> new String[] {r.getString(1), r.getString(2), r.getString(3), r.getString(4)}, k.email == null ? "" : k.email.trim());
            if (c == null || c[3].isEmpty() || !BCrypt.checkpw(k.clave == null ? "" : k.clave, c[3])) { s.mensaje = "Usuario o clave incorrectos."; return s; }
            s.ok = true; s.cedula = c[0]; s.nombre = c[1]; s.rol = c[2];
            Sesiones.crear(s);
            return s;
        }
    }

    /** Partidos segun la Federacion; si difieren en el catalogo local, manda ella. */
    private static List<Partido> sincronizados(Bd db) {
        List<Partido> lista = deFederacion("/partidos", new TypeToken<List<Partido>>() { });
        Map<String, Partido> estadios = new HashMap<>();
        db.lista("SELECT Codigo, Nombre, Ciudad, COALESCE(Latitud,0), COALESCE(Longitud,0) FROM Estadios", r -> {
            Partido e = new Partido();
            e.estadio = r.getString(2); e.ciudad = r.getString(3); e.latitud = r.getDouble(4); e.longitud = r.getDouble(5);
            return estadios.put(r.getString(1), e);
        });
        Map<String, String> locales = new HashMap<>();
        db.lista("SELECT Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo FROM Partidos",
            r -> locales.put(r.getString(1), r.getString(2) + "|" + r.getString(3) + "|" + Bd.iso(r.getString(4)) + "|" + r.getString(5)));
        for (Partido p : lista) {
            Partido e = estadios.get(p.estadioCodigo);
            if (e == null) continue;
            p.estadio = e.estadio; p.ciudad = e.ciudad; p.latitud = e.latitud; p.longitud = e.longitud; p.grupo = Grupos.de(p.local);
            String local = locales.get(p.codigo), remoto = p.local + "|" + p.visitante + "|" + p.fechaHora + "|" + p.estadioCodigo;
            if (local == null)
                db.ejecutar("INSERT INTO Partidos (Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo) VALUES (?,?,?,?,?)", p.codigo, p.local, p.visitante, p.fechaHora.replace('T', ' '), p.estadioCodigo);
            else if (!local.equals(remoto))
                db.ejecutar("UPDATE Partidos SET EquipoLocal=?, EquipoVisitante=?, FechaHora=?, EstadioCodigo=? WHERE Codigo=?", p.local, p.visitante, p.fechaHora.replace('T', ' '), p.estadioCodigo, p.codigo);
        }
        return lista;
    }

    @GET @Path("partidos")
    public List<Partido> partidos() { sesion(); try (Bd db = base()) { return sincronizados(db); } }

    @GET @Path("partidos/{id}/localidades")
    public List<Localidad> localidades(@PathParam("id") String id) {
        sesion();
        return deFederacion("/partidos/" + id + "/localidades", new TypeToken<List<Localidad>>() { });
    }

    @GET @Path("partidos/{id}/asientos")
    public List<Asiento> asientos(@PathParam("id") String id) {
        Sesion s = sesion();
        List<Asiento> asientos = asientosFederacion(id);
        Map<String, Asiento> porCodigo = new HashMap<>();
        for (Asiento a : asientos) porCodigo.put(a.codigo, a);
        try (Bd db = base()) {
            db.lista("SELECT d.AsientoCodigo, COALESCE(CONCAT(o.Nombre,' ',o.Apellido),''), CONCAT(c.Nombre,' ',c.Apellido), f.Numero, f.ClienteCedula FROM DetallesFactura d JOIN Facturas f ON f.Numero = d.FacturaNumero JOIN Clientes c ON c.Cedula = f.ClienteCedula JOIN Asientos a ON a.Codigo = d.AsientoCodigo LEFT JOIN Ocupantes o ON o.DetalleFacturaId = d.Id WHERE a.PartidoCodigo = ?", r -> {
                Asiento a = porCodigo.get(r.getString(1));
                if (a != null && (s.admin() || r.getString(5).equals(s.cedula))) { a.ocupante = r.getString(2); a.comprador = r.getString(3); a.factura = r.getString(4); }
                return null;
            }, id);
        }
        return asientos;
    }

    private static BigDecimal descuento(Bd db, String forma) {
        BigDecimal pct = db.uno("SELECT DescuentoPct FROM FormasPago WHERE Codigo = ?", r -> r.getBigDecimal(1), forma);
        if (pct == null) throw new Fallo(400, "Forma de pago no valida.");
        return pct;
    }

    private record Linea(ItemCompra item, Asiento asiento) { }

    /** Precios segun la Federacion; devuelve cada item con su asiento. */
    private static List<Linea> resolver(List<ItemCompra> items) {
        if (items == null || items.isEmpty()) throw new Fallo(400, "El carrito esta vacio.");
        if (items.stream().map(i -> i.asientoCodigo).distinct().count() != items.size()) throw new Fallo(400, "Hay asientos repetidos.");
        Map<String, Map<String, Asiento>> mapas = new HashMap<>();
        List<Linea> r = new ArrayList<>();
        for (ItemCompra i : items) {
            Asiento a = mapas.computeIfAbsent(i.partidoCodigo, p -> {
                Map<String, Asiento> m = new HashMap<>();
                for (Asiento x : asientosFederacion(p)) m.put(x.codigo, x);
                return m;
            }).get(i.asientoCodigo);
            if (a == null || !a.libre()) throw new Fallo(400, "El asiento " + i.asientoCodigo + " no esta disponible.");
            r.add(new Linea(i, a));
        }
        return r;
    }
    private static BigDecimal subtotal(List<Linea> l) { return l.stream().map(x -> x.asiento().precio).reduce(BigDecimal.ZERO, BigDecimal::add); }

    @POST @Path("cotizaciones")
    public Totales cotizar(Compra c) {
        sesion();
        try (Bd db = base()) { return Reglas.calcular(subtotal(resolver(c.items)), descuento(db, c.formaPago)); }
    }

    private static boolean vacio(String s) { return s == null || s.isBlank(); }

    @POST @Path("compras")
    public ResultadoCompra comprar(Compra c) {
        Sesion s = sesion();
        ResultadoCompra res = new ResultadoCompra();
        if (c.items != null && c.items.stream().anyMatch(i -> vacio(i.nombre) || vacio(i.apellido))) { res.mensaje = "Escriba nombre y apellido de quien ocupa cada asiento."; return res; }
        String numero = "FAC-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        try (Bd db = base()) {
            Set<String> disponibles = new HashSet<>();
            for (Partido p : sincronizados(db)) disponibles.add(p.codigo);
            if (c.items != null && c.items.stream().anyMatch(i -> !disponibles.contains(i.partidoCodigo))) { res.mensaje = "Uno de los partidos ya no esta disponible."; return res; }
            BigDecimal pct = descuento(db, c.formaPago);
            boolean aCredito = "CREDITO".equals(c.formaPago);
            List<Linea> detalle = resolver(c.items);
            Totales t = Reglas.calcular(subtotal(detalle), pct);
            String qr = aCredito ? null : UUID.randomUUID().toString().replace("-", "");
            List<String> tomados = new ArrayList<>();
            int credito = 0;
            try {
                Map<String, List<String>> porLocalidad = new LinkedHashMap<>();
                for (Linea l : detalle) porLocalidad.computeIfAbsent(l.asiento().localidadCodigo, k -> new ArrayList<>()).add(l.asiento().codigo);
                for (Map.Entry<String, List<String>> g : porLocalidad.entrySet()) {
                    Reserva x = new Reserva(); x.localidad = g.getKey(); x.asientos = g.getValue();
                    Resultado r = Remoto.pedir(Resultado.class, "POST", FED + "/asientos/reservar", x);
                    if (!r.ok) throw new Fallo(400, r.mensaje);
                    tomados.addAll(g.getValue());
                }
                if (aCredito) {
                    Credito x = new Credito(); x.cedula = s.cedula; x.monto = t.total; x.plazoMeses = c.plazoMeses;
                    ResultadoCredito r = Remoto.pedir(ResultadoCredito.class, "POST", BANCO + "/creditos", x);
                    if (!r.ok) throw new Fallo(400, "Credito rechazado: " + r.mensaje);
                    credito = r.creditoCodigo;
                }
                db.iniciar();
                db.ejecutar("INSERT INTO Facturas (Numero, Fecha, Subtotal, Descuento, Iva, Total, MetodoPago, ClienteCedula, Estado, CreditoCodigo, CodigoQr) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                    numero, Config.hoy() + " " + LocalTime.now().withNano(0).format(DateTimeFormatter.ISO_LOCAL_TIME), t.subtotal, t.descuento, t.iva, t.total, c.formaPago, s.cedula,
                    aCredito ? "PAGADA" : "PENDIENTE", aCredito ? credito : null, qr);
                for (Linea l : detalle) {
                    int id = db.insertar("INSERT INTO DetallesFactura (FacturaNumero, AsientoCodigo, PrecioUnitario) VALUES (?,?,?)", numero, l.asiento().codigo, l.asiento().precio);
                    db.ejecutar("INSERT INTO Ocupantes VALUES (?,?,?,?)", id, l.item().documento == null ? "" : l.item().documento, l.item().nombre.trim(), l.item().apellido.trim());
                    db.ejecutar("UPDATE Asientos SET Estado = 'OCUPADO' WHERE Codigo = ?", l.asiento().codigo);
                }
                db.confirmar();
            } catch (RuntimeException e) {
                if (!tomados.isEmpty()) Remoto.pedir("POST", FED + "/asientos/liberar", tomados);
                if (credito > 0) Remoto.pedir("DELETE", BANCO + "/creditos/" + credito, null);
                res.mensaje = e instanceof Fallo f && f.estado == 400 ? f.getMessage() : "No se pudo completar la compra: " + e.getMessage();
                return res;
            }
            res.codigoQr = qr;
        }
        res.ok = true; res.mensaje = "Compra registrada " + numero; res.factura = facturas(s.cedula, numero).get(0);
        return res;
    }

    private static List<Factura> facturas(String cedula, String numero) {
        try (Bd db = base()) {
            List<Factura> lista = db.lista("SELECT f.Numero, f.Fecha, CONCAT(c.Nombre,' ',c.Apellido), f.MetodoPago, f.Estado, COALESCE(f.CreditoCodigo,0), f.Subtotal, f.Descuento, f.Iva, f.Total FROM Facturas f JOIN Clientes c ON c.Cedula = f.ClienteCedula WHERE f.ClienteCedula = ? AND (? IS NULL OR f.Numero = ?) ORDER BY f.Numero DESC", r -> {
                Factura f = new Factura();
                f.numero = r.getString(1); f.fecha = Bd.iso(r.getString(2)); f.cliente = r.getString(3); f.formaPago = r.getString(4); f.estado = r.getString(5); f.creditoCodigo = r.getInt(6);
                f.totales.subtotal = r.getBigDecimal(7); f.totales.descuento = r.getBigDecimal(8); f.totales.iva = r.getBigDecimal(9); f.totales.total = r.getBigDecimal(10);
                return f;
            }, cedula, numero, numero);
            for (Factura f : lista)
                f.lineas = db.lista("SELECT CONCAT(p.EquipoLocal,' vs ',p.EquipoVisitante), p.Codigo, l.Descripcion, CONCAT(a.Fila,a.Numero), COALESCE(CONCAT(o.Nombre,' ',o.Apellido),''), d.PrecioUnitario FROM DetallesFactura d JOIN Asientos a ON a.Codigo = d.AsientoCodigo JOIN Partidos p ON p.Codigo = a.PartidoCodigo JOIN Localidades l ON l.Codigo = a.LocalidadCodigo LEFT JOIN Ocupantes o ON o.DetalleFacturaId = d.Id WHERE d.FacturaNumero = ? ORDER BY p.Codigo, l.Descripcion, a.Fila, a.Numero", r -> {
                    LineaFactura x = new LineaFactura();
                    x.partido = r.getString(1); x.partidoCodigo = r.getString(2); x.localidad = r.getString(3); x.asiento = r.getString(4); x.ocupante = r.getString(5); x.precio = r.getBigDecimal(6);
                    return x;
                }, f.numero);
            return lista;
        }
    }

    @GET @Path("compras")
    public List<Factura> misCompras() { return facturas(sesion().cedula, null); }

    private String enlaceDe(String factura) {
        Sesion s = sesion();
        try (Bd db = base()) {
            String codigo = db.uno("SELECT CodigoQr FROM Facturas WHERE Numero = ? AND ClienteCedula = ?", r -> r.getString(1), factura, s.cedula);
            if (codigo == null) throw new Fallo(404, "Esa factura no tiene un pago por QR.");
            return Config.valor("URL_WEB", "http://" + ipLocal() + ":5610") + "/caja?factura=" + factura + "&codigo=" + codigo;
        }
    }
    /** IP de esta PC en la red (no envia paquetes), para que un celular pueda abrir la caja. */
    private static String ipLocal() {
        try (DatagramSocket u = new DatagramSocket()) {
            u.connect(InetAddress.getByName("8.8.8.8"), 53);
            return u.getLocalAddress().getHostAddress();
        } catch (Exception e) { return "localhost"; }
    }

    @GET @Path("compras/{n}/enlace")
    public Resultado enlace(@PathParam("n") String n) { return new Resultado(true, enlaceDe(n)); }

    @GET @Path("compras/{n}/qr") @Produces("image/png")
    public byte[] qr(@PathParam("n") String n) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(new QRCodeWriter().encode(enlaceDe(n), BarcodeFormat.QR_CODE, 260, 260), "PNG", o);
        return o.toByteArray();
    }

    // Sin sesion: los usa la "caja" que se abre al escanear el QR; el codigo secreto autoriza.
    @GET @Path("pagos/{n}")
    public Factura facturaPorQr(@PathParam("n") String n, @QueryParam("codigo") String codigo) {
        String cedula;
        try (Bd db = base()) { cedula = db.uno("SELECT ClienteCedula FROM Facturas WHERE Numero = ? AND CodigoQr = ?", r -> r.getString(1), n, codigo); }
        if (cedula == null) throw new Fallo(404, "El enlace no corresponde a ninguna compra.");
        return facturas(cedula, n).get(0);
    }
    @POST @Path("pagos/{n}")
    public Resultado confirmarPago(@PathParam("n") String n, @QueryParam("codigo") String codigo) {
        try (Bd db = base()) {
            boolean ok = db.ejecutar("UPDATE Facturas SET Estado = 'PAGADA' WHERE Numero = ? AND CodigoQr = ? AND Estado = 'PENDIENTE'", n, codigo) == 1;
            return new Resultado(ok, ok ? "Pago confirmado." : "No hay un pago pendiente para ese codigo.");
        }
    }

    @GET @Path("creditos/{id}/amortizacion")
    public List<Cuota> amortizacion(@PathParam("id") int id) {
        Sesion s = sesion();
        try (Bd db = base()) {
            if (!s.admin() && db.contar("SELECT COUNT(*) FROM Facturas WHERE CreditoCodigo = ? AND ClienteCedula = ?", id, s.cedula) == 0) return List.of();
        }
        return Remoto.pedir(new TypeToken<List<Cuota>>() { }.getType(), "GET", BANCO + "/creditos/" + id + "/amortizacion", null);
    }

    @GET @Path("reportes/ventas/{partido}")
    public List<ResumenVenta> resumenVentas(@PathParam("partido") String partido) {
        admin();
        try (Bd db = base()) {
            return db.lista("SELECT l.Descripcion, COUNT(*), SUM(d.PrecioUnitario) FROM DetallesFactura d JOIN Asientos a ON a.Codigo = d.AsientoCodigo JOIN Localidades l ON l.Codigo = a.LocalidadCodigo WHERE a.PartidoCodigo = ? GROUP BY l.Descripcion ORDER BY l.Descripcion", r -> {
                ResumenVenta v = new ResumenVenta();
                v.localidad = r.getString(1); v.vendidos = r.getInt(2); v.total = r.getBigDecimal(3);
                return v;
            }, partido);
        }
    }

    // ---- CRUD generico del catalogo; la primera columna es la clave ----
    private static final Map<String, String[]> COLUMNAS = new LinkedHashMap<>();
    private static final Map<String, String[]> USOS = new HashMap<>();
    private static void tabla(String nombre, String columnas, String... usos) { COLUMNAS.put(nombre, columnas.split(",")); USOS.put(nombre, usos); }
    static {
        tabla("Paises", "Codigo,Nombre,Continente", "Estadios WHERE PaisCodigo");
        tabla("Estadios", "Codigo,Nombre,Ciudad,CapacidadTotal,PaisCodigo,Latitud,Longitud", "Localidades WHERE EstadioCodigo", "Partidos WHERE EstadioCodigo");
        tabla("Localidades", "Codigo,Descripcion,Capacidad,PrecioBase,EstadioCodigo", "Asientos WHERE LocalidadCodigo");
        tabla("Partidos", "Codigo,EquipoLocal,EquipoVisitante,FechaHora,EstadioCodigo", "Asientos WHERE PartidoCodigo");
        tabla("Clientes", "Cedula,Nombre,Apellido,FechaNacimiento,Genero,Telefono,Email,Rol,Clave", "Facturas WHERE ClienteCedula");
        tabla("FormasPago", "Codigo,Nombre,DescuentoPct", "Facturas WHERE MetodoPago");
    }
    private static String[] columnas(String t) {
        String[] c = COLUMNAS.get(t);
        if (c == null) throw new Fallo(400, "Tabla no valida.");
        return c;
    }

    @GET @Path("tablas")
    public List<String> tablas() { admin(); return new ArrayList<>(COLUMNAS.keySet()); }

    @GET @Path("tablas/{t}")
    public Tabla listarTabla(@PathParam("t") String t) {
        admin();
        String[] cols = columnas(t);
        Tabla tabla = new Tabla();
        tabla.columnas = List.of(cols);
        try (Bd db = base()) {
            tabla.filas = db.lista("SELECT " + String.join(",", cols).replace("Clave", "'' AS Clave") + " FROM " + t + " ORDER BY 1", r -> {
                List<String> f = new ArrayList<>();
                for (int i = 1; i <= cols.length; i++) f.add(Objects.toString(r.getString(i), ""));
                return f;
            });
        }
        return tabla;
    }

    private static Resultado guardar(String t, List<String> valores, boolean nuevo) {
        String[] cols = columnas(t);
        if (valores == null || valores.size() != cols.length || vacio(valores.get(0))) return new Resultado(false, "Complete la clave y los datos.");
        List<String> campos = new ArrayList<>(List.of(cols));
        List<Object> v = new ArrayList<>();
        for (String x : valores) v.add(vacio(x) ? null : x.trim());
        if (t.equals("Clientes")) {
            String clave = valores.get(valores.size() - 1);
            int ult = campos.size() - 1;
            campos.set(ult, "PasswordHash");
            if (!vacio(clave)) v.set(ult, BCrypt.hashpw(clave, BCrypt.gensalt(11)));
            else if (nuevo) return new Resultado(false, "Un cliente nuevo necesita clave.");
            else { campos.remove(ult); v.remove(ult); }
        }
        try (Bd db = base()) {
            int n;
            if (nuevo) n = db.ejecutar("INSERT INTO " + t + " (" + String.join(",", campos) + ") VALUES (" + String.join(",", Collections.nCopies(campos.size(), "?")) + ")", v.toArray());
            else {
                List<Object> p = new ArrayList<>(v.subList(1, v.size()));
                p.add(v.get(0));
                n = db.ejecutar("UPDATE " + t + " SET " + String.join("=?,", campos.subList(1, campos.size())) + "=? WHERE " + campos.get(0) + "=?", p.toArray());
            }
            return new Resultado(n == 1, n == 1 ? "Guardado." : "No se encontro el registro.");
        } catch (Fallo e) { return new Resultado(false, "No se pudo guardar: " + e.getMessage()); }
    }
    @POST @Path("tablas/{t}")
    public Resultado insertar(@PathParam("t") String t, List<String> valores) { admin(); return guardar(t, valores, true); }
    @PUT @Path("tablas/{t}")
    public Resultado modificar(@PathParam("t") String t, List<String> valores) { admin(); return guardar(t, valores, false); }

    @DELETE @Path("tablas/{t}/{clave}")
    public Resultado eliminar(@PathParam("t") String t, @PathParam("clave") String clave) {
        admin();
        String[] cols = columnas(t);
        try (Bd db = base()) {
            for (String uso : USOS.get(t))
                if (db.contar("SELECT COUNT(*) FROM " + uso + " = ?", clave) > 0) return new Resultado(false, "No se puede eliminar: hay registros que lo usan en " + uso.split(" ")[0] + ".");
            boolean ok = db.ejecutar("DELETE FROM " + t + " WHERE " + cols[0] + " = ?", clave) == 1;
            return new Resultado(ok, ok ? "Eliminado." : "No se encontro el registro.");
        }
    }

    // ---- Mashups: moneda (Frankfurter) y rutas (OSRM) ----
    @GET @Path("monedas")
    public Conversion convertir(@QueryParam("monto") BigDecimal monto, @QueryParam("moneda") String moneda) {
        Conversion c = new Conversion();
        String m = moneda == null ? "" : moneda.trim().toUpperCase();
        if (!m.matches("[A-Z]{3}") || monto == null) { c.mensaje = "Moneda no valida."; return c; }
        if (m.equals("USD")) { c.ok = true; c.convertido = monto; c.tasa = BigDecimal.ONE; c.mensaje = Formato.dinero(monto) + " USD"; return c; }
        try {
            JsonObject j = JsonParser.parseString(Remoto.pedir("GET", "https://api.frankfurter.dev/v1/latest?from=USD&to=" + m, null)).getAsJsonObject();
            c.tasa = j.getAsJsonObject("rates").get(m).getAsBigDecimal();
            c.convertido = monto.multiply(c.tasa).setScale(2, RoundingMode.HALF_UP);
            c.fecha = j.get("date").getAsString(); c.ok = true;
            c.mensaje = Formato.dinero(monto) + " USD = " + Formato.dinero(c.convertido) + " " + m;
        } catch (RuntimeException e) { c.mensaje = "No se pudo consultar la tasa de cambio."; }
        return c;
    }

    @POST @Path("rutas")
    public List<Ruta> rutas(Puntos p) {
        sesion();
        List<Ruta> lista = new ArrayList<>();
        JsonObject j;
        try {
            j = JsonParser.parseString(Remoto.pedir("GET", "https://router.project-osrm.org/route/v1/driving/" + p.lonOrigen + "," + p.latOrigen + ";" + p.lonDestino + "," + p.latDestino
                + "?alternatives=true&overview=simplified&geometries=geojson&steps=true", null)).getAsJsonObject();
        } catch (Fallo e) { return lista; } // sin camino por carretera entre los puntos
        for (JsonElement el : j.getAsJsonArray("routes")) {
            JsonObject r = el.getAsJsonObject();
            Ruta ruta = new Ruta();
            ruta.numero = lista.size() + 1; ruta.distanciaKm = r.get("distance").getAsDouble() / 1000; ruta.minutos = r.get("duration").getAsDouble() / 60;
            for (JsonElement c : r.getAsJsonObject("geometry").getAsJsonArray("coordinates")) {
                JsonArray par = c.getAsJsonArray();
                ruta.trazado.add(par.get(1).getAsDouble()); ruta.trazado.add(par.get(0).getAsDouble());
            }
            for (JsonElement pe : r.getAsJsonArray("legs").get(0).getAsJsonObject().getAsJsonArray("steps")) {
                JsonObject paso = pe.getAsJsonObject(), man = paso.getAsJsonObject("maneuver");
                String mod = man.has("modifier") ? man.get("modifier").getAsString() : "";
                String giro = man.get("type").getAsString().equals("arrive") ? "Llegue al destino" : mod.contains("left") ? "Gire a la izquierda" : mod.contains("right") ? "Gire a la derecha" : "Siga";
                String calle = paso.get("name").getAsString();
                ruta.indicaciones.add(giro + (calle.isEmpty() ? "" : " por " + calle) + " (" + Math.round(paso.get("distance").getAsDouble()) + " m)");
            }
            lista.add(ruta);
        }
        return lista;
    }
}
