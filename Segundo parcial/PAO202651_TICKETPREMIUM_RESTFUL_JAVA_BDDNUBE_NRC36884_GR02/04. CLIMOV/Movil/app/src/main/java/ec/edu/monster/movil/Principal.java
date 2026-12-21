package ec.edu.monster.movil;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.*;
import ec.edu.monster.comun.Api;
import ec.edu.monster.comun.Banderas;
import ec.edu.monster.comun.Formato;
import ec.edu.monster.comun.Lugares;
import ec.edu.monster.comun.Lugares.Lugar;
import ec.edu.monster.comun.Mapas;
import ec.edu.monster.comun.Modelos.*;
import java.io.InputStream;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Cliente movil del servicio REST: una sola actividad con las pantallas armadas en codigo. */
public class Principal extends Activity {
    private static final int FONDO = 0xFF0A1326, CAJA = 0xFF132546, BORDE = 0xFF27406F, ORO = 0xFFD4AF55, CLARO = 0xFFE8EDF7, SUAVE = 0xFF8FA0C2;
    private final ExecutorService hilos = Executors.newFixedThreadPool(4);
    private final Handler principal = new Handler(Looper.getMainLooper());
    private final List<ItemCompra> carrito = new ArrayList<>();
    private Api api;
    private Sesion sesion;
    private List<Partido> partidos = new ArrayList<>();
    private LinearLayout contenido;
    private ScrollView desplazamiento;
    private String porPagar;
    private Runnable volver;
    private int pantalla; // cambia al navegar: las respuestas atrasadas se descartan

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(FONDO);
        ingreso();
    }

    @Override public void onBackPressed() {
        if (volver != null) volver.run(); else super.onBackPressed();
    }

    // ---- utilidades ----
    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private TextView texto(String t, int tam, int color) {
        TextView v = new TextView(this);
        v.setText(t); v.setTextSize(tam); v.setTextColor(color); v.setPadding(dp(2), dp(3), dp(2), dp(3));
        return v;
    }
    private TextView texto(String t) { return texto(t, 14, CLARO); }
    private TextView titulo(String t, int tam) {
        TextView v = texto(t, tam, ORO);
        v.setTypeface(v.getTypeface(), android.graphics.Typeface.BOLD);
        v.setGravity(Gravity.CENTER_HORIZONTAL);
        return v;
    }
    private static GradientDrawable fondo(int color, int borde, float radio) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setStroke(2, borde); g.setCornerRadius(radio);
        return g;
    }
    private Button boton(String t, Runnable r) {
        Button b = new Button(this);
        b.setText(t); b.setTextColor(FONDO); b.setBackground(fondo(ORO, ORO, dp(8)));
        b.setOnClickListener(x -> r.run());
        b.setLayoutParams(margen());
        return b;
    }
    private LinearLayout.LayoutParams margen() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(5), 0, dp(5));
        return p;
    }
    private LinearLayout columna(View... hijos) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        for (View h : hijos) l.addView(h);
        return l;
    }
    private LinearLayout marco(View... hijos) {
        LinearLayout l = columna(hijos);
        l.setPadding(dp(12), dp(10), dp(12), dp(10));
        l.setBackground(fondo(CAJA, BORDE, dp(12)));
        l.setLayoutParams(margen());
        return l;
    }
    private EditText campo(String pista, String valor) {
        EditText e = new EditText(this);
        e.setHint(pista); e.setText(valor); e.setTextColor(CLARO); e.setHintTextColor(SUAVE); e.setSingleLine(true);
        return e;
    }
    private Spinner lista(List<?> opciones) {
        Spinner s = new Spinner(this);
        ArrayAdapter<Object> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<Object>(opciones));
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(a);
        s.setLayoutParams(margen());
        return s;
    }
    private void alElegir(Spinner s, Consumer<Integer> r) {
        s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int i, long id) { r.accept(i); }
            public void onNothingSelected(AdapterView<?> p) { }
        });
    }
    private void aviso(String m) { new AlertDialog.Builder(this).setTitle("TicketPremium").setMessage(m).setPositiveButton("OK", null).show(); }

    /** Llama al servicio fuera del hilo principal. */
    private <T> void pedir(Supplier<T> consulta, Consumer<T> luego) {
        int desde = pantalla;
        hilos.execute(() -> {
            try {
                T r = consulta.get();
                principal.post(() -> { if (desde == pantalla) luego.accept(r); });
            } catch (RuntimeException e) {
                principal.post(() -> aviso(e.getMessage()));
            }
        });
    }

    private ImageView imagen(String url, int alto) {
        ImageView v = new ImageView(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(alto)));
        hilos.execute(() -> {
            try (InputStream in = new URL(url).openStream()) {
                android.graphics.Bitmap b = BitmapFactory.decodeStream(in);
                principal.post(() -> v.setImageBitmap(b));
            } catch (java.io.IOException ignorada) { } // sin bandera si no hay internet
        });
        return v;
    }

    private WebView mapa(int alto, Consumer<String> alAvisar) {
        WebView w = new WebView(this);
        w.getSettings().setJavaScriptEnabled(true);
        w.setBackgroundColor(Color.parseColor("#10203f"));
        w.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(alto)));
        // Que el mapa se pueda arrastrar y ampliar sin que se mueva la pantalla.
        w.getSettings().setBuiltInZoomControls(true);
        w.getSettings().setDisplayZoomControls(false);
        w.setOnTouchListener((v, e) -> { v.getParent().requestDisallowInterceptTouchEvent(true); return false; });
        w.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                if (u.startsWith("https://asiento.local/") || u.startsWith("https://ruta.local/")) alAvisar.accept(Uri.decode(u.substring(u.lastIndexOf('/') + 1)));
                return true;
            }
        });
        return w;
    }
    private void mostrar(WebView w, String html) { w.loadDataWithBaseURL("https://ticketpremium.local/", Mapas.pagina(html), "text/html", "utf-8", null); }

    // ---- ingreso y navegacion ----
    private void ingreso() {
        pantalla++; volver = null; sesion = null; carrito.clear();
        SharedPreferences pref = getPreferences(MODE_PRIVATE);
        EditText correo = campo("Correo", ""), clave = campo("Clave", ""), servidor = campo("Servidor (IP)", pref.getString("servidor", ""));
        correo.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        clave.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout l = columna(titulo("MUNDIAL DE FÚTBOL 2030", 26), titulo("Ticket Premium Monster", 16), correo, clave, servidor,
            boton("Ingresar", () -> {
                Api nueva = new Api(servidor.getText().toString());
                String c = correo.getText().toString().trim(), k = clave.getText().toString();
                pedir(() -> nueva.ingresar(c, k), r -> {
                    if (!r.ok) { aviso(r.mensaje); return; }
                    api = nueva; sesion = r;
                    pref.edit().putString("servidor", servidor.getText().toString()).apply();
                    pedir(api::partidos, p -> { partidos = p; armar(); verPartidos(); });
                });
            }));
        l.setPadding(dp(24), dp(48), dp(24), dp(24));
        ScrollView s = new ScrollView(this);
        s.setBackgroundColor(FONDO);
        s.addView(l);
        setContentView(s);
    }

    private void armar() {
        LinearLayout barra = new LinearLayout(this);
        String[] nombres = {"Partidos", "Carrito", "Compras", "Cómo llegar", "Rutas", "Salir"};
        Runnable[] acciones = {this::verPartidos, this::verCarrito, this::verCompras, () -> verRutas(true, null), () -> verRutas(false, null), this::ingreso};
        for (int i = 0; i < nombres.length; i++) {
            TextView t = texto(nombres[i], 14, CLARO);
            t.setPadding(dp(14), dp(14), dp(14), dp(14));
            int n = i;
            t.setOnClickListener(v -> acciones[n].run());
            barra.addView(t);
        }
        HorizontalScrollView h = new HorizontalScrollView(this);
        h.setBackgroundColor(CAJA);
        h.addView(barra);
        contenido = columna();
        contenido.setPadding(dp(10), dp(8), dp(10), dp(24));
        desplazamiento = new ScrollView(this);
        desplazamiento.addView(contenido);
        LinearLayout raiz = columna(h, desplazamiento);
        raiz.setBackgroundColor(FONDO);
        raiz.setFitsSystemWindows(true);
        setContentView(raiz);
    }

    private void nueva(String encabezado) {
        pantalla++; volver = null;
        contenido.removeAllViews();
        desplazamiento.scrollTo(0, 0);
        contenido.addView(titulo(encabezado, 22));
    }

    private Partido partido(String codigo) {
        for (Partido p : partidos) if (p.codigo.equals(codigo)) return p;
        return null;
    }

    private View versus(Partido p) {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER);
        for (String equipo : new String[] {p.local, null, p.visitante}) {
            if (equipo == null) { l.addView(titulo("VS", 18)); continue; }
            LinearLayout c = columna(imagen(Banderas.url(equipo), 36), titulo(equipo, 14));
            c.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            l.addView(c);
        }
        return l;
    }

    // ---- pantallas ----
    private void verPartidos() {
        nueva("CATÁLOGO DE PARTIDOS");
        for (Partido p : partidos) {
            TextView dato = texto(p.grupo + " · " + p.estadio + " · " + p.fecha(), 13, ORO);
            dato.setGravity(Gravity.CENTER);
            contenido.addView(marco(versus(p), dato, boton("Ver asientos", () -> verAsientos(p))));
        }
    }

    private void verAsientos(Partido p) {
        nueva(p.grupo);
        volver = this::verPartidos;
        TextView total = titulo("", 15), info = texto("Toque los asientos verdes para agregarlos.");
        Runnable contar = () -> total.setText("🛒 " + carrito.size() + " entrada(s) en el carrito");
        WebView w = mapa(360, codigo -> {
            boolean quitado = false;
            for (Iterator<ItemCompra> i = carrito.iterator(); i.hasNext();) if (i.next().asientoCodigo.equals(codigo)) { i.remove(); quitado = true; }
            if (!quitado) {
                ItemCompra i = new ItemCompra();
                i.partidoCodigo = p.codigo; i.asientoCodigo = codigo; i.nombre = ""; i.apellido = ""; i.documento = "";
                carrito.add(i);
            }
            contar.run();
        });
        contenido.addView(versus(p));
        contenido.addView(w);
        contenido.addView(total);
        contenido.addView(marco(info));
        contenido.addView(boton("Ir al carrito", this::verCarrito));
        contar.run();
        pedir(() -> api.asientos(p.codigo), a -> {
            List<String> elegidos = new ArrayList<>();
            for (ItemCompra i : carrito) elegidos.add(i.asientoCodigo);
            mostrar(w, Mapas.estadio(a, elegidos));
        });
        pedir(() -> api.localidades(p.codigo), l -> {
            StringBuilder s = new StringBuilder();
            for (Localidad x : l) s.append(x).append('\n');
            info.setText(s.toString().trim());
        });
    }

    private void verCarrito() {
        nueva("CARRITO");
        if (carrito.isEmpty()) { contenido.addView(texto("Tu carrito está vacío.")); return; }
        Set<String> codigos = new LinkedHashSet<>();
        for (ItemCompra i : carrito) codigos.add(i.partidoCodigo);
        pedir(() -> {
            Set<String> libres = new HashSet<>();
            for (String c : codigos) for (Asiento a : api.asientos(c)) if (a.libre()) libres.add(a.codigo);
            return libres;
        }, this::llenarCarrito);
    }

    private void llenarCarrito(Set<String> libres) {
        int antes = carrito.size();
        for (Iterator<ItemCompra> i = carrito.iterator(); i.hasNext();) if (!libres.contains(i.next().asientoCodigo)) i.remove();
        if (carrito.size() < antes) contenido.addView(texto("Se quitaron " + (antes - carrito.size()) + " asiento(s) ya comprados.", 14, ORO));
        if (carrito.isEmpty()) return;
        for (ItemCompra i : carrito) {
            Partido p = partido(i.partidoCodigo);
            EditText nombre = campo("Nombre de quien ocupa", i.nombre), apellido = campo("Apellido", i.apellido);
            nombre.addTextChangedListener(alEscribir(v -> i.nombre = v));
            apellido.addTextChangedListener(alEscribir(v -> i.apellido = v));
            contenido.addView(marco(texto((p == null ? i.partidoCodigo : p.local + " vs " + p.visitante + " (" + p.grupo + ")") + "\n" + i.asientoCodigo), nombre, apellido,
                boton("Quitar", () -> { carrito.remove(i); verCarrito(); })));
        }
        Spinner forma = lista(Arrays.asList("EFECTIVO", "CREDITO"));
        EditText plazo = campo("Plazo en meses (3 a 18)", "12");
        plazo.setInputType(InputType.TYPE_CLASS_NUMBER);
        TextView textoPlazo = texto("Plazo del crédito (3 a 18 meses)"), total = titulo("", 17);
        alElegir(forma, i -> {
            textoPlazo.setVisibility(i == 1 ? View.VISIBLE : View.GONE);
            plazo.setVisibility(i == 1 ? View.VISIBLE : View.GONE);
            total.setText("");
        });
        Button comprar = boton("Comprar", () -> { });
        comprar.setOnClickListener(x -> {
            String f = (String) forma.getSelectedItem();
            int meses;
            try { meses = Integer.parseInt(plazo.getText().toString().trim()); } catch (NumberFormatException e) { meses = 0; }
            int m = meses;
            List<ItemCompra> c = new ArrayList<>(carrito);
            comprar.setEnabled(false);
            pedir(() -> {
                try { return api.comprar(c, f, m); }
                catch (Api.Error e) { ResultadoCompra r = new ResultadoCompra(); r.mensaje = e.getMessage(); return r; }
            }, r -> {
                comprar.setEnabled(true);
                aviso(r.mensaje);
                if (!r.ok) return;
                carrito.clear();
                porPagar = r.factura.numero;
                verCompras();
            });
        });
        for (View v : new View[] {texto("Forma de pago"), forma, textoPlazo, plazo,
            boton("Calcular total", () -> {
                String f = (String) forma.getSelectedItem();
                List<ItemCompra> c = new ArrayList<>(carrito);
                pedir(() -> api.cotizar(c, f), t -> total.setText("Subtotal $" + Formato.dinero(t.subtotal) + "\nDescuento $" + Formato.dinero(t.descuento)
                    + "\nIVA $" + Formato.dinero(t.iva) + "\nTOTAL $" + Formato.dinero(t.total)));
            }), total, comprar, boton("Vaciar", () -> { carrito.clear(); verCarrito(); })})
            contenido.addView(v);
    }

    private static TextWatcher alEscribir(Consumer<String> r) {
        return new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { r.accept(s.toString()); }
            public void afterTextChanged(Editable e) { }
        };
    }

    private void verCompras() {
        nueva("MIS COMPRAS");
        TextView cargando = texto("Cargando facturas...");
        contenido.addView(cargando);
        pedir(api::misCompras, facturas -> {
            contenido.removeView(cargando);
            if (porPagar != null) {
                String numero = porPagar; porPagar = null;
                for (Factura f : facturas) if (f.numero.equals(numero)) { verFactura(f); return; }
            }
            if (facturas.isEmpty()) contenido.addView(texto("Todavía no tiene compras."));
            for (Factura f : facturas)
                for (LineaFactura l : f.lineas) {
                    Partido p = partido(l.partidoCodigo);
                    LinearLayout b = marco(texto("#" + f.numero, 11, ORO), texto(p == null ? l.partido : p.local + "  VS  " + p.visitante, 17, CLARO),
                        texto(p == null ? "" : p.grupo + " · " + p.estadio, 12, SUAVE), titulo("ASIENTO " + l.asiento, 17),
                        texto("Ocupa: " + l.ocupante), texto(l.localidad), texto(Formato.fecha(f.fecha) + " · " + f.formaPago + " · " + f.estado, 11, f.estado.equals("PAGADA") ? 0xFF66BB6A : 0xFFF9A825),
                        titulo("$" + Formato.dinero(l.precio), 21));
                    b.setBackground(fondo(CAJA, ORO, dp(12)));
                    b.setOnClickListener(v -> verFactura(f));
                    contenido.addView(b);
                }
        });
    }

    private void verFactura(Factura f) {
        nueva("FACTURA");
        volver = this::verCompras;
        StringBuilder s = new StringBuilder(f.cliente + " compró\n" + f.numero + "\n" + f.formaPago + " · " + f.estado
            + "\nSubtotal $" + Formato.dinero(f.totales.subtotal) + "\nDescuento $" + Formato.dinero(f.totales.descuento)
            + "\nIVA $" + Formato.dinero(f.totales.iva) + "\nTOTAL $" + Formato.dinero(f.totales.total));
        for (LineaFactura l : f.lineas) s.append("\n\n").append(l.partido).append("\n").append(l.localidad).append(" ").append(l.asiento).append(": ").append(l.ocupante);
        contenido.addView(marco(texto(s.toString())));
        if (f.estado.equals("PENDIENTE")) {
            ImageView qr = new ImageView(this);
            qr.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(220)));
            contenido.addView(texto("Falta pagar en efectivo: escanee el QR con otro celular o toque Abrir caja."));
            contenido.addView(qr);
            pedir(() -> api.qr(f.numero), png -> qr.setImageBitmap(BitmapFactory.decodeByteArray(png, 0, png.length)));
            contenido.addView(boton("Abrir caja", () -> pedir(() -> api.enlacePago(f.numero), e -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(e))))));
            contenido.addView(boton("Ya pagué, actualizar", () -> { porPagar = f.numero; verCompras(); }));
        }
        if (f.creditoCodigo > 0) {
            TextView t = texto("");
            contenido.addView(marco(titulo("Amortización", 16), t));
            pedir(() -> api.amortizacion(f.creditoCodigo), cuotas -> {
                StringBuilder a = new StringBuilder("# | cuota | interés | capital | saldo");
                for (Cuota q : cuotas) a.append('\n').append(q.numero).append(" | ").append(Formato.dinero(q.valor)).append(" | ").append(Formato.dinero(q.interes))
                    .append(" | ").append(Formato.dinero(q.capital)).append(" | ").append(Formato.dinero(q.saldo));
                t.setText(a.toString());
            });
        }
        Spinner moneda = lista(Arrays.asList("USD", "EUR", "GBP", "MXN", "CAD"));
        TextView convertido = texto("");
        contenido.addView(moneda);
        contenido.addView(boton("Convertir total", () -> {
            String m = (String) moneda.getSelectedItem();
            pedir(() -> api.convertir(f.totales.total, m), r -> convertido.setText(r.mensaje));
        }));
        contenido.addView(convertido);
        Set<String> codigos = new LinkedHashSet<>();
        for (LineaFactura l : f.lineas) codigos.add(l.partidoCodigo);
        for (String codigo : codigos) {
            Partido p = partido(codigo);
            if (p == null) continue;
            WebView w = mapa(440, x -> { });
            contenido.addView(texto(p.grupo + ": " + p.local + " vs " + p.visitante + " - " + p.estadio, 15, ORO));
            contenido.addView(w);
            pedir(() -> api.asientos(codigo), a -> mostrar(w, Mapas.estadio(a, new ArrayList<>())));
        }
    }

    private void verRutas(boolean alEstadio, Partido elegido) {
        nueva(alEstadio ? "CÓMO LLEGAR" : "RUTAS");
        TextView indicaciones = texto("Toque el mapa para elegir " + (alEstadio ? "su punto de partida." : "partida y destino."));
        List<Lugar> lugares = Lugares.todos(partidos);
        Lugar[] puntos = {null, null}; // origen, destino
        WebView[] w = {null};
        Consumer<List<Ruta>> dibujar = r -> mostrar(w[0], Mapas.navegador(lugares, puntos[0], puntos[1], r, alEstadio));
        w[0] = mapa(440, dato -> {
            String[] v = dato.split(",");
            puntos[0] = new Lugar("Partida", Double.parseDouble(v[0]), Double.parseDouble(v[1]), false);
            puntos[1] = new Lugar("Destino", Double.parseDouble(v[2]), Double.parseDouble(v[3]), false);
            indicaciones.setText("Calculando la ruta...");
            pedir(() -> api.rutas(puntos[0].latitud, puntos[0].longitud, puntos[1].latitud, puntos[1].longitud), r -> {
                StringBuilder s = new StringBuilder(r.isEmpty() ? "No hay camino por carretera entre esos puntos." : "");
                for (Ruta x : r) s.append(x).append('\n');
                if (!r.isEmpty()) for (String i : r.get(0).indicaciones) s.append('\n').append(i);
                indicaciones.setText(s.toString());
                dibujar.accept(r);
            });
        });
        if (alEstadio && !partidos.isEmpty()) {
            Spinner s = lista(partidos);
            alElegir(s, i -> { puntos[0] = null; puntos[1] = Lugares.estadio(partidos.get(i)); dibujar.accept(new ArrayList<>()); });
            if (elegido != null) s.setSelection(partidos.indexOf(elegido));
            contenido.addView(s);
        } else dibujar.accept(new ArrayList<>());
        contenido.addView(w[0]);
        contenido.addView(indicaciones);
    }
}
