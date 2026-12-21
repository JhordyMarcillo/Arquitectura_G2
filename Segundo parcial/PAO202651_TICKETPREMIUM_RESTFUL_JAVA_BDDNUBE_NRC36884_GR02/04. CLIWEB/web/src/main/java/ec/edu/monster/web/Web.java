package ec.edu.monster.web;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import ec.edu.monster.comun.Api;
import ec.edu.monster.comun.Banderas;
import ec.edu.monster.comun.Formato;
import ec.edu.monster.comun.Lugares;
import ec.edu.monster.comun.Lugares.Lugar;
import ec.edu.monster.comun.Mapas;
import ec.edu.monster.comun.Modelos.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/** Cliente web del servicio REST; el token y el carrito viven en la sesion web. */
public final class Web {
    private static final String SERVIDOR = System.getenv("SERVIDOR");
    private static final Map<String, Estado> SESIONES = new ConcurrentHashMap<>();

    private static final class Estado {
        final Api api = new Api(SERVIDOR);
        Sesion sesion; String mensaje; List<ItemCompra> carrito = new ArrayList<>();
    }

    private record Pedido(String ruta, Map<String, List<String>> datos) {
        String dato(String n) { List<String> l = datos.get(n); return l == null ? null : l.get(0); }
        List<String> todos(String n) { return datos.getOrDefault(n, List.of()); }
    }

    private static final class Redirigir extends RuntimeException { final String a; Redirigir(String a) { this.a = a; } }

    public static void main(String[] args) throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress(5610), 0);
        s.setExecutor(Executors.newCachedThreadPool());
        s.createContext("/", Web::atender);
        s.start();
        System.out.println("Web en http://localhost:5610");
    }

    private static void leer(Map<String, List<String>> m, String q) {
        if (q == null || q.isEmpty()) return;
        for (String par : q.split("&")) {
            int i = par.indexOf('=');
            String k = URLDecoder.decode(i < 0 ? par : par.substring(0, i), StandardCharsets.UTF_8);
            m.computeIfAbsent(k, x -> new ArrayList<>()).add(i < 0 ? "" : URLDecoder.decode(par.substring(i + 1), StandardCharsets.UTF_8));
        }
    }

    private static void responder(HttpExchange x, int estado, String tipo, byte[] cuerpo) throws IOException {
        x.getResponseHeaders().set("Content-Type", tipo);
        x.sendResponseHeaders(estado, cuerpo.length == 0 ? -1 : cuerpo.length);
        if (cuerpo.length > 0) x.getResponseBody().write(cuerpo);
        x.close();
    }

    private static void atender(HttpExchange x) throws IOException {
        String ruta = x.getRequestURI().getPath();
        if (ruta.equals("/portada.png")) {
            try (InputStream in = Web.class.getResourceAsStream("/portada.png")) { responder(x, 200, "image/png", in.readAllBytes()); }
            return;
        }
        if (ruta.equals("/favicon.ico")) { responder(x, 404, "text/plain", new byte[0]); return; }
        boolean post = x.getRequestMethod().equals("POST");
        Map<String, List<String>> datos = new HashMap<>();
        leer(datos, x.getRequestURI().getRawQuery());
        if (post) leer(datos, new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        Pedido p = new Pedido(ruta, datos);

        String cookie = x.getRequestHeaders().getFirst("Cookie"), id = null;
        if (cookie != null) for (String c : cookie.split(";")) if (c.trim().startsWith("tp=")) id = c.trim().substring(3);
        Estado e = id == null ? null : SESIONES.get(id);
        if (e == null) {
            id = UUID.randomUUID().toString().replace("-", "");
            SESIONES.put(id, e = new Estado());
            x.getResponseHeaders().add("Set-Cookie", "tp=" + id + "; Path=/; HttpOnly; SameSite=Lax");
        }
        synchronized (e) {
            try {
                if (e.sesion == null && !ruta.equals("/entrar") && !ruta.startsWith("/caja")) throw new Redirigir("/entrar");
                if (ruta.startsWith("/estado/")) {
                    String numero = ruta.substring(8);
                    String estado = e.api.misCompras().stream().filter(f -> f.numero.equals(numero)).map(f -> f.estado).findFirst().orElse("");
                    responder(x, 200, "text/plain", estado.getBytes(StandardCharsets.UTF_8));
                    return;
                }
                String cuerpo = pagina(e, p, post);
                responder(x, 200, "text/html; charset=utf-8", plantilla(e, ruta, cuerpo).getBytes(StandardCharsets.UTF_8));
            } catch (Redirigir r) {
                x.getResponseHeaders().set("Location", r.a);
                responder(x, 303, "text/plain", new byte[0]);
            } catch (Api.Error ex) {
                if (ex.getMessage().contains("Sesion no valida")) { e.sesion = null; e.api.token = null; }
                e.mensaje = ex.getMessage();
                if (ruta.equals("/entrar") || ruta.equals("/carrito") || ruta.startsWith("/caja")) {
                    responder(x, 200, "text/html; charset=utf-8", plantilla(e, ruta, "<p><a href='/'>Volver al inicio</a></p>").getBytes(StandardCharsets.UTF_8));
                } else {
                    x.getResponseHeaders().set("Location", e.sesion == null ? "/entrar" : "/carrito");
                    responder(x, 303, "text/plain", new byte[0]);
                }
            } catch (RuntimeException ex) {
                ex.printStackTrace();
                responder(x, 500, "text/plain; charset=utf-8", "Error interno".getBytes(StandardCharsets.UTF_8));
            }
        }
    }

    private static String pagina(Estado e, Pedido p, boolean post) {
        String[] r = p.ruta().substring(1).split("/", 3);
        String que = r[0], id = r.length > 1 ? r[1] : null;
        switch (que) {
            case "": return inicio();
            case "entrar": return post ? entrar(e, p) : formularioIngreso();
            case "salir": e.sesion = null; e.api.token = null; e.carrito.clear(); throw new Redirigir("/entrar");
            case "partidos": return partidos(e);
            case "partido": return partido(e, id);
            case "agregar": if (post) agregar(e, p); throw new Redirigir("/carrito");
            case "quitar": if (post) e.carrito.removeIf(i -> i.asientoCodigo.equals(p.dato("asiento"))); throw new Redirigir("/carrito");
            case "vaciar": e.carrito.clear(); throw new Redirigir("/carrito");
            case "carrito": return carrito(e);
            case "comprar": if (post) comprar(e, p); throw new Redirigir("/carrito");
            case "compras": return compras(e);
            case "compra": return compra(e, id, p.dato("moneda"));
            case "caja": return caja(e, p, post);
            case "rutas": return rutas(e, id, p.dato("p"));
            case "admin": return admin(e, p, id, r.length > 2 ? r[2] : null, post);
            default: throw new Redirigir("/");
        }
    }

    // ---- utilidades de HTML ----
    private static String h(String s) { return Mapas.escapar(s); }
    private static String d(java.math.BigDecimal v) { return Formato.dinero(v); }
    private static String u(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8).replace("+", "%20"); }
    private static String mini(String equipo) { return "<img class='mini' src='" + Banderas.url(equipo) + "' alt=''>"; }
    private static String oculto(String n, String v) { return "<input type='hidden' name='" + n + "' value='" + h(v) + "'>"; }

    private static final String ESTILO = """
         :root{--fondo:#0a1326;--caja:#132546;--borde:#27406f;--oro:#d4af55;--texto:#e8edf7;--suave:#8fa0c2}
         *{box-sizing:border-box} body{font-family:system-ui,sans-serif;margin:0;background:var(--fondo);color:var(--texto);min-height:100vh}
         h1,h2,h3,.titulo,.marca,button,.boton{font-family:Oswald,'Arial Narrow',sans-serif;letter-spacing:.4px;text-transform:uppercase}
         h2{font-size:30px;margin:8px 0 2px} a{color:var(--oro);text-decoration:none}
         nav{display:flex;gap:6px;flex-wrap:wrap;padding:12px 24px;background:#0e1b36;border-bottom:1px solid var(--borde);align-items:center}
         .marca{color:var(--oro);font-size:20px;margin-right:18px}
         nav a:not(.boton){color:var(--texto);padding:6px 10px;border-radius:6px} nav a.activo{background:var(--caja);outline:1px solid var(--borde)}
         .insignia{background:#c62828;border-radius:9px;padding:0 6px;font-size:12px;margin-left:4px}
         main{max-width:1150px;margin:auto;padding:20px}
         .tarjeta{background:var(--caja);border:1px solid var(--borde);border-radius:12px;padding:16px;margin:10px 0}
         .rejilla{display:grid;grid-template-columns:repeat(auto-fill,minmax(300px,1fr));gap:14px} .rejilla>*{margin:0}
         .dos{display:grid;grid-template-columns:repeat(auto-fit,minmax(300px,1fr));gap:12px;align-items:start} .dos>*{margin:0}
         .lado{display:grid;grid-template-columns:minmax(0,1fr) 320px;gap:16px;align-items:start} @media(max-width:800px){.lado{grid-template-columns:1fr}}
         input,select,button,.boton{font-size:15px;padding:9px 12px;border-radius:7px;border:1px solid var(--borde)}
         input,select{font-family:inherit;background:#0e1b36;color:var(--texto)} input[readonly]{opacity:.6}
         button,.boton{background:var(--oro);border-color:var(--oro);color:#10192f;cursor:pointer;display:inline-block;text-align:center} button:disabled{opacity:.5}
         .borde{background:transparent;color:var(--oro)} .rojo{background:#c62828;border-color:#c62828;color:#fff} .ancho{width:100%}
         table{width:100%;border-collapse:collapse;background:var(--caja);border-radius:12px;overflow:hidden} th{color:var(--oro);text-align:left} td,th{border-bottom:1px solid var(--borde);padding:10px;font-size:14px}
         .suave{color:var(--suave);font-size:13px} .msg{background:#1f3c6d;border-left:4px solid var(--oro);padding:12px;border-radius:8px}
         .versus{display:flex;align-items:center;justify-content:space-around;text-align:center;gap:8px} .versus img{width:56px;height:38px;object-fit:cover;border-radius:4px;display:block;margin:0 auto 6px}
         .versus b{font-family:Oswald,sans-serif;font-size:17px} .vs{color:var(--oro);font:700 22px Oswald,sans-serif}
         .mini{width:26px;height:18px;object-fit:cover;border-radius:3px;vertical-align:middle;margin:0 4px}
         .fila{display:flex;justify-content:space-between;gap:10px;align-items:center;padding:7px 0}
         .pasos{display:flex;justify-content:center;gap:28px;margin:14px;color:#66bb6a;font:500 14px Oswald,sans-serif;text-transform:uppercase} .pasos .actual{color:var(--oro)}
         .mapa{background:var(--caja);color:#111;border-radius:12px;padding:8px;border:1px solid var(--borde)} .mapa>div{background:#fff;border-radius:6px}
         .mapa>div#info{background:#10203f}
         .pestanas{display:flex;flex-wrap:wrap;gap:4px;border-bottom:2px solid var(--borde);margin:12px 0} .pestanas a{padding:9px 16px;border-radius:8px 8px 0 0;color:var(--texto)} .pestanas a.activo{background:var(--oro);color:#10192f;font-weight:700}
         .boleto{display:block;color:var(--texto);background:linear-gradient(160deg,#14264a,#0d1a35);border:1px solid var(--borde);border-left:6px solid var(--oro);border-radius:12px;padding:18px 22px}
         .boleto:hover{border-color:var(--oro)}
         .boleto .chip{display:inline-block;background:#26324a;color:var(--oro);border-radius:12px;padding:4px 10px;font:700 12px ui-monospace,monospace}
         .boleto .equipos{margin:12px 0 8px;font:700 17px Oswald,sans-serif}
         .boleto small{display:block;color:var(--suave);text-transform:uppercase;font-size:11px;margin-top:10px}
         .boleto .codigo{font:700 18px ui-monospace,monospace}
         .boleto .pie{display:flex;justify-content:space-between;align-items:flex-end;border-top:1px dashed var(--borde);margin-top:14px}
         .boleto .precio{font:700 24px ui-monospace,monospace;color:var(--oro)}
        """;

    private static String plantilla(Estado e, String ruta, String cuerpo) {
        StringBuilder s = new StringBuilder("<!doctype html><html lang='es'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Ticket Premium Monster</title>"
            + "<link href='https://fonts.googleapis.com/css2?family=Oswald:wght@500;700&display=swap' rel='stylesheet'><style>" + ESTILO + "</style></head><body><nav><span class='marca'>🎟 Ticket Premium Monster</span>");
        if (e.sesion != null) {
            s.append(enlace("/", "Inicio", ruta.equals("/"))).append(enlace("/partidos", "Partidos", ruta.startsWith("/partido")))
                .append(enlace("/rutas", "Rutas", ruta.startsWith("/rutas"))).append(enlace("/compras", "Mis compras", ruta.startsWith("/compra")))
                .append(enlace("/carrito", "Carrito" + (e.carrito.isEmpty() ? "" : " <span class='insignia'>" + e.carrito.size() + "</span>"), ruta.equals("/carrito")));
            if (e.sesion.admin()) s.append("<a href='/admin' class='boton borde'>Administración</a>");
            s.append("<span style='margin-left:auto' class='suave'>" + h(e.sesion.nombre) + " (" + h(e.sesion.rol) + ")</span><a href='/salir' class='boton borde'>Cerrar sesión</a>");
        }
        s.append("</nav><main>");
        if (e.mensaje != null) { s.append("<p class='msg'>" + h(e.mensaje) + "</p>"); e.mensaje = null; }
        return s.append(cuerpo).append("</main></body></html>").toString();
    }
    private static String enlace(String a, String texto, boolean activo) { return "<a href='" + a + "'" + (activo ? " class='activo'" : "") + ">" + texto + "</a>"; }

    // ---- paginas ----
    private static String formularioIngreso() {
        return "<div class='tarjeta' style='max-width:380px;margin:7vh auto;padding:28px;text-align:center'><h2 style='color:var(--oro)'>Mundial de Fútbol 2030</h2><p class='suave'>Ingrese para reservar sus boletos</p>"
            + "<form method='post' action='/entrar'><p><input name='email' type='email' placeholder='Correo' required class='ancho'></p><p><input name='clave' type='password' placeholder='Clave' required class='ancho'></p><button class='ancho'>Ingresar</button></form></div>";
    }
    private static String entrar(Estado e, Pedido p) {
        Sesion s = e.api.ingresar(p.dato("email"), p.dato("clave"));
        if (!s.ok) { e.mensaje = s.mensaje; return formularioIngreso(); }
        e.sesion = s; e.carrito.clear();
        throw new Redirigir("/");
    }

    private static String inicio() {
        StringBuilder s = new StringBuilder("<div class='tarjeta dos' style='padding:36px;align-items:center'><div><h1 style='font-size:52px;line-height:1.05;margin:0'>Mundial de Fútbol<br><span style='color:var(--oro)'>2030</span></h1>"
            + "<p class='suave' style='font-size:15px'>Vive la emoción del torneo más grande del planeta. Reserva tus boletos en los estadios más icónicos de Norteamérica.</p><div style='display:flex;gap:34px;margin:22px 0'>");
        String[][] cifras = {{"3", "Países sede"}, {"48", "Selecciones"}, {"104", "Partidos"}, {"16", "Estadios"}};
        for (String[] c : cifras) s.append("<div><div style='font:700 40px Oswald,sans-serif;color:var(--oro)'>" + c[0] + "</div><div class='suave'>" + c[1] + "</div></div>");
        return s.append("</div><a class='boton' href='/partidos'>Ver partidos disponibles</a></div><div style='text-align:center'><img src='/portada.png' alt='Portada' style='max-width:100%;border-radius:14px'></div></div>").toString();
    }

    private static String partidos(Estado e) {
        StringBuilder s = new StringBuilder("<h2>Catálogo de partidos</h2><div class='suave'>MUNDIAL FIFA 2030 · USA · MÉXICO · CANADÁ</div>"
            + "<p><input placeholder='Buscar selección, grupo, estadio o ciudad' style='width:340px;max-width:100%' oninput=\"document.querySelectorAll('[data-t]').forEach(c => c.hidden = !c.dataset.t.includes(this.value.toLowerCase()))\"></p><div class='rejilla'>");
        for (Partido p : e.api.partidos())
            s.append("<div class='tarjeta' data-t=\"" + h((p.local + " " + p.visitante + " " + p.estadio + " " + p.ciudad + " " + p.grupo).toLowerCase()) + "\">"
                + "<div style='text-align:center;margin-bottom:8px'><span style='background:#26324a;color:var(--oro);border-radius:12px;padding:3px 12px;font:700 13px Oswald,sans-serif;text-transform:uppercase'>" + h(p.grupo) + "</span></div>"
                + "<div class='versus'><div><img src='" + Banderas.url(p.local) + "' alt=''><b>" + h(p.local) + "</b></div><span class='vs'>VS</span><div><img src='" + Banderas.url(p.visitante) + "' alt=''><b>" + h(p.visitante) + "</b></div></div>"
                + "<hr style='border-color:var(--borde)'><div class='fila'><div><span style='color:var(--oro)'>" + h(p.estadio) + "</span><div class='suave'>" + h(p.ciudad) + "</div></div>"
                + "<div style='text-align:right'>" + Formato.fecha(p.fechaHora.substring(0, 10)) + "<div class='suave'>" + p.fechaHora.substring(11) + " hrs</div></div></div>"
                + "<a class='boton ancho' href='/partido/" + p.codigo + "'>Ver asientos</a><div style='text-align:center;margin-top:8px'><a href='/rutas/" + p.codigo + "'>Cómo llegar</a></div></div>");
        return s.append("</div>").toString();
    }

    private static Partido buscar(Estado e, String codigo) {
        return e.api.partidos().stream().filter(p -> p.codigo.equals(codigo)).findFirst().orElseThrow(() -> new Redirigir("/partidos"));
    }

    private static String partido(Estado e, String id) {
        Partido p = buscar(e, id);
        List<String> seleccion = e.carrito.stream().filter(i -> i.partidoCodigo.equals(id)).map(i -> i.asientoCodigo).toList();
        StringBuilder s = new StringBuilder("<div class='tarjeta fila'><h2>" + mini(p.local) + " " + h(p.local) + " <span class='vs'>vs</span> " + h(p.visitante) + " " + mini(p.visitante) + "</h2>"
            + "<div style='text-align:right'><b>" + h(p.grupo) + "</b> · <span style='color:var(--oro)'>" + h(p.estadio) + "</span><div class='suave'>" + p.fecha() + "</div></div></div>"
            + "<div class='lado'><div><div class='tarjeta'>" + Mapas.estadio(e.api.asientos(id), seleccion) + "</div>"
            + "<table><tr><th>Localidad</th><th style='text-align:center'>Asientos libres</th><th style='text-align:right'>Precio</th></tr>");
        for (Localidad l : e.api.localidades(id))
            s.append("<tr><td>" + h(l.descripcion) + "</td><td style='text-align:center'>" + l.disponibles + "</td><td style='text-align:right'><b>$" + d(l.precio) + "</b></td></tr>");
        s.append("</table></div><form method='post' action='/agregar' class='tarjeta' onsubmit=\"this.asientos.value=[...elegidos].join(',')\"><h3>🛒 Tus entradas</h3><div id='lista'></div>"
            + "<div class='fila'><b>Total (sin IVA)</b><b id='total' style='color:var(--oro)'>$0.00</b></div>" + oculto("partido", id) + "<input type='hidden' name='asientos'><button class='ancho'>Continuar al carrito</button></form></div>");
        s.append("<script>var elegidos = new Set(" + new Gson().toJson(seleccion) + ");");
        s.append("""
            function pintar() {
              let total = 0; const filas = [];
              elegidos.forEach(c => {
                const r = document.querySelector(`rect[data-c="${c}"]`); if (!r) return;
                const m = r.dataset.i.match(/^(.*) (\\S+) \\$([\\d.,]+) -/); if (!m) return;
                total += parseFloat(m[3]);
                filas.push(`<div class="fila"><span>${m[1]}<div class="suave">Asiento ${m[2]}</div></span><b>$${m[3]}</b></div>`);
              });
              document.getElementById('lista').innerHTML = filas.join('') || '<p class="suave">Haz clic en un asiento verde del estadio.</p>';
              document.getElementById('total').textContent = '$' + total.toFixed(2);
            }
            window.alSeleccionar = c => { elegidos.has(c) ? elegidos.delete(c) : elegidos.add(c); pintar(); };
            pintar();
            </script>""");
        return s.toString();
    }

    private static void agregar(Estado e, Pedido p) {
        String partido = p.dato("partido");
        String[] elegidos = Arrays.stream(Objects.toString(p.dato("asientos"), "").split(",")).filter(a -> !a.isEmpty()).toArray(String[]::new);
        Map<String, ItemCompra> previos = new HashMap<>();
        for (ItemCompra i : e.carrito) if (i.partidoCodigo.equals(partido)) previos.put(i.asientoCodigo, i);
        e.carrito.removeIf(i -> i.partidoCodigo.equals(partido));
        for (String a : elegidos) {
            ItemCompra i = previos.get(a);
            if (i == null) { i = new ItemCompra(); i.partidoCodigo = partido; i.asientoCodigo = a; i.nombre = ""; i.apellido = ""; i.documento = ""; }
            e.carrito.add(i);
        }
        e.mensaje = elegidos.length + " asiento(s) de este partido en el carrito. Puede agregar otros partidos.";
    }

    /** Quita del carrito los asientos que ya no estan libres. */
    private static int depurar(Estado e) {
        Set<String> libres = new HashSet<>();
        e.carrito.stream().map(i -> i.partidoCodigo).distinct().forEach(p -> e.api.asientos(p).stream().filter(Asiento::libre).forEach(a -> libres.add(a.codigo)));
        int antes = e.carrito.size();
        e.carrito.removeIf(i -> !libres.contains(i.asientoCodigo));
        return antes - e.carrito.size();
    }

    private static String carrito(Estado e) {
        StringBuilder s = new StringBuilder("<h2>Facturación</h2><div class='suave'>COMPLETA TU COMPRA</div><div class='pasos'><span>✓ Partidos</span><span>✓ Asientos</span><span class='actual'>③ Pago</span></div>");
        int quitados = e.carrito.isEmpty() ? 0 : depurar(e);
        if (quitados > 0) s.append("<p class='msg'>Se quitaron " + quitados + " asiento(s) que ya estaban comprados.</p>");
        if (e.carrito.isEmpty())
            return s.append("<div style='text-align:center;padding:50px'><h2 class='suave'>Tu carrito está vacío</h2><p class='suave'>Selecciona asientos antes de continuar.</p><a class='boton borde' href='/partidos'>Buscar partidos</a></div>").toString();
        Map<String, Partido> partidos = porCodigo(e);
        Totales efectivo = null, credito = null;
        try { efectivo = e.api.cotizar(e.carrito, "EFECTIVO"); credito = e.api.cotizar(e.carrito, "CREDITO"); }
        catch (Api.Error ex) {
            if (ex.getMessage().contains("Sesion")) throw ex;
            s.append("<p class='msg'>" + h(ex.getMessage()) + " <a href='/vaciar'>Vaciar carrito</a></p>");
        }
        s.append("<form id='quitar' method='post' action='/quitar'></form><form method='post' action='/comprar' class='lado' onsubmit=\"setTimeout(() => this.querySelector('.pagar').disabled = true)\">"
            + "<div class='tarjeta'><div class='fila'><h3>Resumen de entradas</h3><a class='boton rojo' href='/vaciar'>Vaciar carrito</a></div>");
        for (ItemCompra x : e.carrito) {
            Partido p = partidos.get(x.partidoCodigo);
            s.append("<div style='border-top:1px solid var(--borde);padding:10px 0'><div class='fila'><div>");
            if (p != null) s.append(mini(p.local) + "<b>" + h(p.local) + " vs " + h(p.visitante) + "</b>" + mini(p.visitante) + "<div class='suave'>" + h(p.grupo) + " · " + h(p.estadio) + " · " + p.fecha() + "</div>");
            s.append("<div>Asiento " + h(x.asientoCodigo) + "</div></div><button class='rojo' form='quitar' name='asiento' value='" + h(x.asientoCodigo) + "' title='Quitar'>🗑</button></div>"
                + oculto("partido", x.partidoCodigo) + oculto("asiento", x.asientoCodigo)
                + "<input name='nombre' value='" + h(x.nombre) + "' placeholder='Nombre de quien ocupa' required> <input name='apellido' value='" + h(x.apellido) + "' placeholder='Apellido' required></div>");
        }
        s.append("</div>");
        if (efectivo != null && credito != null) {
            s.append("<div class='tarjeta'><h3>Total a pagar</h3><select name='forma' class='ancho' onchange='forma_(this.value)'><option value='EFECTIVO'>Efectivo (12% de descuento)</option><option value='CREDITO'>Crédito directo</option></select>"
                + "<p id='plazo' hidden>Plazo <input name='plazo' type='number' min='3' max='18' value='12' style='width:80px'> meses</p>");
            for (Totales t : new Totales[] {efectivo, credito}) {
                s.append("<div data-f='" + (t == efectivo ? "EFECTIVO'" : "CREDITO' hidden") + "><div class='fila'><span class='suave'>Subtotal</span><b>$" + d(t.subtotal) + "</b></div>");
                if (t.descuento.signum() > 0) s.append("<div class='fila'><span class='suave'>Descuento (12%)</span><b style='color:#66bb6a'>-$" + d(t.descuento) + "</b></div>");
                s.append("<div class='fila'><span class='suave'>IVA (15%)</span><b>$" + d(t.iva) + "</b></div><div class='fila' style='border-top:1px solid var(--borde)'><b>Total</b><b style='color:var(--oro);font-size:24px'>$" + d(t.total) + "</b></div></div>");
            }
            s.append("<button class='ancho pagar'>Pagar ahora</button></div><script>function forma_(f) { document.getElementById('plazo').hidden = f !== 'CREDITO'; document.querySelectorAll('[data-f]').forEach(p => p.hidden = p.dataset.f !== f); }</script>");
        }
        return s.append("</form>").toString();
    }

    private static Map<String, Partido> porCodigo(Estado e) {
        Map<String, Partido> m = new HashMap<>();
        for (Partido p : e.api.partidos()) m.put(p.codigo, p);
        return m;
    }

    private static void comprar(Estado e, Pedido p) {
        List<String> partidos = p.todos("partido"), asientos = p.todos("asiento"), nombres = p.todos("nombre"), apellidos = p.todos("apellido");
        List<ItemCompra> items = new ArrayList<>();
        for (int k = 0; k < asientos.size(); k++) {
            ItemCompra i = new ItemCompra();
            i.partidoCodigo = partidos.get(k); i.asientoCodigo = asientos.get(k); i.nombre = nombres.get(k); i.apellido = apellidos.get(k); i.documento = "";
            items.add(i);
        }
        e.carrito = items;
        int plazo;
        try { plazo = Integer.parseInt(Objects.toString(p.dato("plazo"), "0")); } catch (NumberFormatException ex) { plazo = 0; }
        ResultadoCompra r = e.api.comprar(items, p.dato("forma"), plazo);
        e.mensaje = r.mensaje;
        if (!r.ok) return;
        e.carrito = new ArrayList<>();
        throw new Redirigir("/compra/" + r.factura.numero);
    }

    private static String compras(Estado e) {
        List<Factura> facturas = e.api.misCompras();
        if (facturas.isEmpty()) return "<h2>✉ Mis compras</h2><p>Todavía no tiene compras.</p>";
        Map<String, Partido> partidos = porCodigo(e);
        StringBuilder s = new StringBuilder("<h2>✉ Mis compras</h2><div class='rejilla'>");
        for (Factura f : facturas)
            for (LineaFactura l : f.lineas) {
                Partido p = partidos.get(l.partidoCodigo);
                s.append("<a class='boleto' href='/compra/" + f.numero + "'><span class='chip'>#" + f.numero + "</span><div class='equipos'>"
                    + (p == null ? h(l.partido) : mini(p.local) + " " + h(p.local) + " <span class='vs'>VS</span> " + mini(p.visitante) + " " + h(p.visitante)) + "</div>"
                    + (p == null ? "" : "<div class='suave'>" + h(p.grupo) + "</div>")
                    + "<small>Asiento</small><div class='codigo'>" + h(l.asiento) + "</div><small>Ocupa</small><div>" + h(l.ocupante) + "</div><small>Localidad</small><div>" + h(l.localidad) + "</div>"
                    + "<small>Estadio</small><div>" + (p == null ? "" : h(p.estadio)) + "</div><div class='pie'><div><small>" + Formato.fecha(f.fecha) + "</small>"
                    + "<small style='color:" + (f.estado.equals("PAGADA") ? "#66bb6a" : "#f9a825") + "'>" + f.formaPago + " · " + f.estado + "</small></div><span class='precio'>$" + d(l.precio) + "</span></div></a>");
            }
        return s.append("</div>").toString();
    }

    private static String compra(Estado e, String id, String moneda) {
        Factura f = e.api.misCompras().stream().filter(x -> x.numero.equals(id)).findFirst().orElseThrow(() -> new Redirigir("/compras"));
        StringBuilder s = new StringBuilder("<h2>" + h(f.cliente) + " compró · Factura " + f.numero + "</h2><p>" + f.formaPago + " · " + f.estado + " · " + Formato.fecha(f.fecha) + "</p>");
        Map<String, List<LineaFactura>> porPartido = new LinkedHashMap<>();
        for (LineaFactura l : f.lineas) porPartido.computeIfAbsent(l.partido, k -> new ArrayList<>()).add(l);
        porPartido.forEach((partido, lineas) -> {
            Map<String, Integer> cuenta = new LinkedHashMap<>();
            for (LineaFactura l : lineas) cuenta.merge(l.localidad, 1, Integer::sum);
            s.append("<div class='tarjeta'><h3 style='margin:0 0 4px'>" + h(partido) + "</h3><p class='suave'>"
                + h(String.join(" · ", cuenta.entrySet().stream().map(c -> c.getValue() + " en " + c.getKey()).toList()))
                + "</p><table><tr><th>Localidad</th><th>Asiento</th><th>Nombre de quien ocupa</th><th style='text-align:right'>Precio</th></tr>");
            for (LineaFactura l : lineas) s.append("<tr><td>" + h(l.localidad) + "</td><td>" + h(l.asiento) + "</td><td>" + h(l.ocupante) + "</td><td style='text-align:right'>$" + d(l.precio) + "</td></tr>");
            s.append("</table></div>");
        });
        s.append("<div class='dos'><div class='tarjeta'>Subtotal $" + d(f.totales.subtotal) + " · Descuento $" + d(f.totales.descuento) + " · IVA $" + d(f.totales.iva) + " · <b>Total $" + d(f.totales.total) + "</b>"
            + "<form method='get'>Ver en <select name='moneda'>");
        for (String m : new String[] {"USD", "EUR", "GBP", "MXN", "CAD"}) s.append("<option" + (m.equals(moneda) ? " selected" : "") + ">" + m + "</option>");
        s.append("</select> <button>Convertir</button> <b>" + (moneda == null ? "" : h(e.api.convertir(f.totales.total, moneda).mensaje)) + "</b></form></div>");
        if (f.estado.equals("PENDIENTE")) {
            s.append("<div class='tarjeta'><b>Falta pagar $" + d(f.totales.total) + " en efectivo</b><p>1. Escanee el QR con la cámara del celular (misma red).<br>2. Se abre la caja: toque \"Confirmar pago\".<br>3. Esta pantalla cambia sola a PAGADA.</p>"
                + "<img src='data:image/png;base64," + Base64.getEncoder().encodeToString(e.api.qr(id)) + "' alt='QR de pago' width='200'><br><a href='" + h(e.api.enlacePago(id)) + "' target='_blank'>Sin celular: abrir la caja en este equipo</a></div>"
                + "<script>setInterval(async () => { if ((await (await fetch('/estado/" + f.numero + "')).text()) === 'PAGADA') location.reload(); }, 3000);</script>");
        }
        s.append("</div>");
        if (f.creditoCodigo > 0) {
            s.append("<h3>Tabla de amortización</h3><table><tr><th># Cuota</th><th>Valor cuota</th><th>Interés pagado</th><th>Capital pagado</th><th>Saldo</th></tr>");
            for (Cuota q : e.api.amortizacion(f.creditoCodigo)) s.append("<tr><td>" + q.numero + "</td><td>" + d(q.valor) + "</td><td>" + d(q.interes) + "</td><td>" + d(q.capital) + "</td><td>" + d(q.saldo) + "</td></tr>");
            s.append("</table>");
        }
        Map<String, Partido> partidos = porCodigo(e);
        for (String codigo : f.lineas.stream().map(l -> l.partidoCodigo).distinct().toList()) {
            Partido p = partidos.get(codigo);
            if (p == null) continue;
            s.append("<h3>" + h(p.local) + " vs " + h(p.visitante) + " — " + h(p.grupo) + " — " + h(p.estadio) + " · <a href='/rutas/" + p.codigo + "'>Cómo llegar</a></h3>"
                + "<iframe scrolling='no' srcdoc=\"" + h(Mapas.pagina(Mapas.estadio(e.api.asientos(codigo), List.of()))) + "\" onload=\"this.style.height=this.contentDocument.body.scrollHeight+'px'\" style='width:100%;border:0;background:#10203f;border-radius:12px'></iframe>");
        }
        return s.toString();
    }

    /** Caja: se abre al escanear el QR (sin sesion; el codigo del enlace autoriza). */
    private static String caja(Estado e, Pedido p, boolean post) {
        String factura = p.dato("factura"), codigo = p.dato("codigo");
        if (factura == null || codigo == null) return "<h2>Caja TicketPremium</h2><p class='msg'>El enlace no corresponde a ninguna compra.</p>";
        if (post) {
            e.mensaje = e.api.confirmarPago(factura, codigo).mensaje;
            throw new Redirigir("/caja?factura=" + u(factura) + "&codigo=" + u(codigo));
        }
        Factura f = e.api.facturaPorQr(factura, codigo);
        return "<h2>Caja TicketPremium</h2><div class='tarjeta' style='max-width:420px'>Factura " + f.numero + "<br>Cliente: " + h(f.cliente) + "<br>Entradas: " + f.lineas.size() + "<br><h2>$" + d(f.totales.total) + "</h2>"
            + (f.estado.equals("PENDIENTE") ? "<form method='post' action='/caja'>" + oculto("factura", factura) + oculto("codigo", codigo) + "<button style='width:100%'>Confirmar pago en efectivo</button></form>" : "<b>PAGADA ✔</b>") + "</div>";
    }

    /** Sin id: ruta libre entre dos puntos; con id (partido): destino fijo en su estadio. */
    private static String rutas(Estado e, String id, String puntos) {
        List<Partido> partidos = e.api.partidos();
        Partido partido = partidos.stream().filter(x -> x.codigo.equals(id)).findFirst().orElse(null);
        Lugar origen = null, destino = partido == null ? null : Lugares.estadio(partido);
        List<Ruta> rutas = List.of();
        boolean calculado = false;
        if (puntos != null) {
            try {
                double[] v = Arrays.stream(puntos.split(",")).mapToDouble(Double::parseDouble).toArray();
                if (v.length == 4) {
                    origen = new Lugar("Partida", v[0], v[1], false); destino = new Lugar("Destino", v[2], v[3], false);
                    rutas = e.api.rutas(v[0], v[1], v[2], v[3]); calculado = true;
                }
            } catch (NumberFormatException ignorada) { }
        }
        StringBuilder s = new StringBuilder("<h2>" + h(partido == null ? "Rutas" : "Cómo llegar a " + partido.estadio) + "</h2><script>window.alElegirRuta = function (s) { location.href = location.pathname + '?p=' + s; };</script>"
            + "<div class='mapa'>" + Mapas.navegador(Lugares.todos(partidos), origen, destino, rutas, partido != null) + "</div>");
        if (calculado && rutas.isEmpty()) s.append("<p class='msg'>No hay camino por carretera entre esos dos puntos.</p>");
        for (Ruta r : rutas) {
            s.append("<details class='tarjeta'><summary>" + h(r.toString()) + "</summary><ol>");
            for (String i : r.indicaciones) s.append("<li>" + h(i) + "</li>");
            s.append("</ol></details>");
        }
        return s.toString();
    }

    // ---- administracion (el servicio verifica el rol) ----
    private static String admin(Estado e, Pedido p, String accion, String tabla, boolean post) {
        if (!e.sesion.admin()) throw new Redirigir("/");
        if (post) {
            tabla = p.dato("tabla");
            e.mensaje = "eliminar".equals(accion) ? e.api.eliminar(tabla, p.dato("clave")).mensaje
                : e.api.guardar(tabla, p.todos("valores"), "true".equals(p.dato("nuevo"))).mensaje;
            throw new Redirigir("/admin/tabla/" + u(tabla));
        }
        StringBuilder s = new StringBuilder("<h2>Administración</h2><div class='pestanas'>");
        for (String t : e.api.tablas()) s.append(enlace("/admin/tabla/" + t, t, t.equals(tabla)));
        s.append(enlace("/admin/reporte", "Reporte de ventas", "reporte".equals(accion))).append("</div>");
        if ("tabla".equals(accion)) {
            Tabla t = e.api.tabla(tabla);
            s.append("<p><a class='boton' href='/admin/editar/" + tabla + "'>Registrar nuevo</a></p><table><tr>");
            for (String c : t.columnas) s.append("<th>" + h(c) + "</th>");
            s.append("<th></th></tr>");
            for (List<String> f : t.filas) {
                s.append("<tr>");
                for (String v : f) s.append("<td>" + h(v) + "</td>");
                s.append("<td style='white-space:nowrap'><a class='boton' href='/admin/editar/" + tabla + "?clave=" + u(f.get(0)) + "'>✎</a> <form method='post' action='/admin/eliminar' style='display:inline' onsubmit=\"return confirm('¿Eliminar?')\">"
                    + oculto("tabla", tabla) + oculto("clave", f.get(0)) + "<button class='rojo' title='Eliminar'>🗑</button></form></td></tr>");
            }
            s.append("</table>");
        } else if ("editar".equals(accion)) {
            Tabla t = e.api.tabla(tabla);
            String clave = p.dato("clave");
            List<String> valores = t.filas.stream().filter(f -> f.get(0).equals(clave)).findFirst().orElse(Collections.nCopies(t.columnas.size(), ""));
            s.append("<h3>" + (clave == null ? "Nuevo" : "Editar") + " · " + h(tabla) + "</h3><form method='post' action='/admin/guardar' class='tarjeta'>" + oculto("tabla", tabla) + oculto("nuevo", String.valueOf(clave == null)));
            for (int i = 0; i < t.columnas.size(); i++)
                s.append("<p><label>" + h(t.columnas.get(i)) + " <input name='valores' value='" + h(valores.get(i)) + "' type='" + (t.columnas.get(i).equals("Clave") ? "password" : "text") + "'" + (i == 0 && clave != null ? " readonly" : "") + "></label></p>");
            s.append("<button>Guardar</button></form>");
        } else if ("reporte".equals(accion)) {
            List<Partido> partidos = e.api.partidos();
            String id = p.dato("id");
            s.append("<h3>Resumen de ventas de un partido</h3><form method='get'><select name='id'>");
            for (Partido x : partidos) s.append("<option value='" + x.codigo + "'" + (x.codigo.equals(id) ? " selected" : "") + ">" + h(x.toString()) + "</option>");
            s.append("</select> <button>Ver</button></form>");
            for (Partido x : partidos) {
                if (!x.codigo.equals(id)) continue;
                s.append("<p><b>Partido:</b> " + h(x.local) + " vs " + h(x.visitante) + "<br><b>Fecha:</b> " + x.fecha() + "</p><table><tr><th>Localidad</th><th>Vendidos</th><th>Total recaudado</th></tr>");
                for (ResumenVenta v : e.api.resumenVentas(id)) s.append("<tr><td>" + h(v.localidad) + "</td><td>" + v.vendidos + "</td><td>$" + d(v.total) + "</td></tr>");
                s.append("</table>");
            }
        } else s.append("<p class='suave'>Elija una tabla para gestionarla, o genere el reporte de ventas de un partido.</p>");
        return s.toString();
    }
}
