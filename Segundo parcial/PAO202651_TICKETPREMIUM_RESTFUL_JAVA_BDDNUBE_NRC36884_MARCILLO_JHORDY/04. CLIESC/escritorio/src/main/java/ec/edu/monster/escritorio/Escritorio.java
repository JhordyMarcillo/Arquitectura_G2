package ec.edu.monster.escritorio;

import com.sun.net.httpserver.HttpServer;
import ec.edu.monster.comun.Api;
import ec.edu.monster.comun.Banderas;
import ec.edu.monster.comun.Formato;
import ec.edu.monster.comun.Lugares;
import ec.edu.monster.comun.Lugares.Lugar;
import ec.edu.monster.comun.Mapas;
import ec.edu.monster.comun.Modelos.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

/** Cliente de escritorio del servicio REST. */
public class Escritorio extends Application {
    private final List<ItemCompra> carrito = new ArrayList<>();
    private Api api;
    private Sesion s;
    private Stage ventana;
    private TabPane pestanas;
    private String servidor = System.getenv().getOrDefault("SERVIDOR", "localhost"), porPagar;
    private Map<String, Partido> partidos = new LinkedHashMap<>();
    // Los mapas se sirven por http local: OpenStreetMap rechaza las teselas si no hay Referer.
    private final Map<String, String> paginas = new ConcurrentHashMap<>();
    private final AtomicInteger consecutivo = new AtomicInteger();
    private HttpServer local;

    @Override public void start(Stage stage) throws IOException {
        ventana = stage;
        local = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        local.createContext("/", x -> {
            byte[] b = paginas.getOrDefault(x.getRequestURI().getPath(), "").getBytes(StandardCharsets.UTF_8);
            x.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            x.sendResponseHeaders(200, b.length == 0 ? -1 : b.length);
            if (b.length > 0) x.getResponseBody().write(b);
            x.close();
        });
        local.start();
        ventana.setTitle("Ticket Premium Monster - Mundial 2030 (Marcillo Jhordy)");
        ventana.setOnCloseRequest(e -> { local.stop(0); Platform.exit(); });
        ingreso();
        ventana.show();
    }

    private void escena(javafx.scene.Parent raiz) {
        if (ventana.getScene() == null) {
            Scene e = new Scene(raiz, 1280, 800);
            e.getStylesheets().add(getClass().getResource("/estilos.css").toExternalForm());
            ventana.setScene(e);
        } else ventana.getScene().setRoot(raiz);
    }

    // ---- utilidades ----
    private static Label texto(String t) { Label l = new Label(t); l.setWrapText(true); return l; }
    private static Label suave(String t) { Label l = texto(t); l.getStyleClass().add("suave"); return l; }
    private static Label titulo(String t, int tam) { Label l = new Label(t); l.getStyleClass().add("titulo"); l.setStyle("-fx-font-size:" + tam + "px"); return l; }
    private static Button boton(String t, Runnable r) { Button b = new Button(t); b.setOnAction(e -> r.run()); return b; }
    private static HBox fila(Node... n) { HBox h = new HBox(8, n); h.setAlignment(Pos.CENTER_LEFT); h.setPadding(new Insets(4)); return h; }
    private static VBox columna(Node... n) { VBox v = new VBox(8, n); v.setPadding(new Insets(8)); return v; }
    private static ScrollPane desplazable(Node n) { ScrollPane p = new ScrollPane(n); p.setFitToWidth(true); return p; }
    private static ImageView bandera(String equipo, double ancho) {
        ImageView v = new ImageView(new Image(Banderas.url(equipo), true));
        v.setFitWidth(ancho); v.setPreserveRatio(true);
        return v;
    }
    private static void aviso(String m) { Alert a = new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK); a.setHeaderText(null); a.showAndWait(); }

    /** Llama al servicio fuera del hilo de la interfaz. */
    private <T> void pedir(Supplier<T> consulta, Consumer<T> luego) {
        Task<T> t = new Task<>() { @Override protected T call() { return consulta.get(); } };
        t.setOnSucceeded(e -> luego.accept(t.getValue()));
        t.setOnFailed(e -> aviso(t.getException().getMessage()));
        Thread h = new Thread(t); h.setDaemon(true); h.start();
    }

    // El WebKit de JavaFX pinta mal las teselas con transformaciones 3D; ademas el mapa ocupa toda la vista.
    private static final String AJUSTE_MAPA = "<script>window.L_DISABLE_3D=true</script><style>#m{height:calc(100vh - 44px)!important}</style>";

    private WebView mapa(Consumer<String> alAvisar) {
        WebView w = new WebView();
        w.getEngine().setUserAgent("TicketPremium/1.0");
        w.getEngine().setOnAlert(e -> alAvisar.accept(e.getData()));
        return w;
    }
    private void mostrar(WebView w, String html) {
        String ruta = "/" + consecutivo.incrementAndGet();
        paginas.put(ruta, Mapas.pagina(html));
        w.getEngine().load("http://127.0.0.1:" + local.getAddress().getPort() + ruta);
    }

    // ---- ingreso y ventana principal ----
    private void ingreso() {
        TextField correo = new TextField(), direccion = new TextField(servidor);
        PasswordField clave = new PasswordField();
        Button entrar = new Button("Ingresar");
        entrar.setDefaultButton(true);
        entrar.setOnAction(e -> {
            servidor = direccion.getText();
            api = new Api(servidor);
            String c = correo.getText(), k = clave.getText();
            pedir(() -> api.ingresar(c, k), r -> {
                if (!r.ok) { aviso(r.mensaje); return; }
                s = r;
                pedir(api::partidos, this::principal);
            });
        });
        VBox p = columna(titulo("MUNDIAL DE FÚTBOL 2030", 30), suave("Ticket Premium Monster - ingrese para reservar sus boletos"),
            texto("Correo"), correo, texto("Clave"), clave, texto("Servidor (IP)"), direccion, entrar);
        p.setMaxSize(360, 340);
        escena(new StackPane(p));
    }

    private void principal(List<Partido> lista) {
        partidos = new LinkedHashMap<>();
        for (Partido p : lista) partidos.put(p.codigo, p);
        pestanas = new TabPane();
        pestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        pestana("Inicio", inicio());
        pestana("Partidos", panelPartidos());
        pestana("Carrito", panelCarrito());
        pestana("Mis compras", panelCompras());
        pestana("Cómo llegar", panelRutas(true));
        pestana("Rutas", panelRutas(false));
        if (s.admin()) { pestana("Administración", panelAdmin()); pestana("Reporte de ventas", panelReporte()); }
        VBox.setVgrow(pestanas, Priority.ALWAYS);
        Region hueco = new Region(); HBox.setHgrow(hueco, Priority.ALWAYS);
        escena(columna(fila(titulo("🎟 TICKET PREMIUM MONSTER", 22), hueco, suave(s.nombre + " (" + s.rol + ")"),
            boton("Cerrar sesión", () -> { s = null; carrito.clear(); ingreso(); })), pestanas));
    }
    private Tab pestana(String nombre, Node contenido) { Tab t = new Tab(nombre, contenido); pestanas.getTabs().add(t); return t; }
    /** Ejecuta la accion cada vez que se abre la pestana. */
    private void alAbrir(String nombre, Runnable r) {
        pestanas.getSelectionModel().selectedItemProperty().addListener((o, antes, t) -> { if (t != null && t.getText().equals(nombre)) r.run(); });
    }

    private Node inicio() {
        HBox cifras = new HBox(34);
        for (String[] c : new String[][] {{"3", "Países sede"}, {"48", "Selecciones"}, {"104", "Partidos"}, {"16", "Estadios"}}) cifras.getChildren().add(new VBox(titulo(c[0], 40), suave(c[1])));
        VBox izquierda = columna(titulo("MUNDIAL DE FÚTBOL", 48), titulo("2030", 48),
            suave("Vive la emoción del torneo más grande del planeta. Reserva tus boletos en los estadios más icónicos de Norteamérica."),
            cifras, boton("VER PARTIDOS DISPONIBLES", () -> pestanas.getSelectionModel().select(1)));
        izquierda.setAlignment(Pos.CENTER_LEFT); izquierda.setPrefWidth(520);
        ImageView foto = new ImageView(new Image(getClass().getResourceAsStream("/portada.png")));
        foto.setFitHeight(520); foto.setFitWidth(640); foto.setPreserveRatio(true);
        HBox h = new HBox(30, izquierda, foto);
        h.setAlignment(Pos.CENTER); h.getStyleClass().add("tarjeta");
        return h;
    }

    private Node tarjeta(Partido p) {
        Label vs = titulo("VS", 20);
        vs.setMinWidth(Region.USE_PREF_SIZE);
        VBox local = new VBox(4, bandera(p.local, 56), titulo(p.local, 15)), visita = new VBox(4, bandera(p.visitante, 56), titulo(p.visitante, 15));
        local.setAlignment(Pos.CENTER); visita.setAlignment(Pos.CENTER); local.setPrefWidth(110); visita.setPrefWidth(110);
        HBox versus = new HBox(4, local, vs, visita);
        versus.setAlignment(Pos.CENTER);
        VBox v = new VBox(6, titulo(p.grupo.toUpperCase(), 13), versus, titulo(p.estadio, 13), suave(p.ciudad + " · " + p.fecha()));
        v.setAlignment(Pos.CENTER); v.getStyleClass().add("tarjeta"); v.setPrefWidth(292);
        return v;
    }

    private Node panelPartidos() {
        FlowPane lista = new FlowPane(12, 12);
        lista.setPadding(new Insets(8));
        ScrollPane catalogo = desplazable(lista);
        BorderPane vista = new BorderPane();
        StackPane panel = new StackPane(catalogo, vista);
        vista.setVisible(false);
        Label info = texto("");
        VBox entradas = new VBox(6);
        entradas.getStyleClass().add("tarjeta"); entradas.setPrefWidth(240);
        Partido[] actual = {null};
        List<Asiento> asientos = new ArrayList<>();
        Runnable pintar = () -> {
            entradas.getChildren().setAll(titulo("TUS ENTRADAS", 18));
            for (ItemCompra i : carrito) {
                String t = i.partidoCodigo + " · " + i.asientoCodigo;
                for (Asiento a : asientos) if (a.codigo.equals(i.asientoCodigo)) t = a.localidad + " " + a.nombreCorto() + "  $" + Formato.dinero(a.precio);
                entradas.getChildren().add(texto(t));
            }
            entradas.getChildren().add(suave(carrito.isEmpty() ? "Sin asientos seleccionados." : carrito.size() + " entrada(s). Pague en la pestaña Carrito."));
        };
        WebView web = mapa(mensaje -> {
            String codigo = mensaje.substring(mensaje.lastIndexOf('/') + 1);
            if (!carrito.removeIf(i -> i.asientoCodigo.equals(codigo))) {
                ItemCompra i = new ItemCompra();
                i.partidoCodigo = actual[0].codigo; i.asientoCodigo = codigo; i.nombre = ""; i.apellido = ""; i.documento = "";
                carrito.add(i);
            }
            pintar.run();
        });
        Runnable cargar = () -> {
            Partido p = actual[0];
            pedir(() -> Map.entry(api.asientos(p.codigo), api.localidades(p.codigo)), r -> {
                asientos.clear(); asientos.addAll(r.getKey());
                info.setText(p.grupo + ": " + p.local + " vs " + p.visitante + "   |   " + String.join("   |   ", r.getValue().stream().map(Localidad::toString).toList()));
                mostrar(web, Mapas.estadio(asientos, carrito.stream().map(i -> i.asientoCodigo).toList()));
                pintar.run();
            });
        };
        for (Partido p : partidos.values()) {
            Node t = tarjeta(p);
            t.setStyle("-fx-cursor:hand");
            t.setOnMouseClicked(e -> { actual[0] = p; catalogo.setVisible(false); vista.setVisible(true); cargar.run(); });
            lista.getChildren().add(t);
        }
        vista.setTop(columna(boton("← Volver a los partidos", () -> { actual[0] = null; vista.setVisible(false); catalogo.setVisible(true); }), info));
        vista.setCenter(web);
        vista.setRight(entradas);
        alAbrir("Partidos", () -> { if (actual[0] != null) cargar.run(); });
        pintar.run();
        return panel;
    }

    private Node panelCarrito() {
        VBox items = new VBox(6);
        ComboBox<String> forma = new ComboBox<>(FXCollections.observableArrayList("EFECTIVO", "CREDITO"));
        forma.getSelectionModel().selectFirst();
        TextField plazo = new TextField("12");
        plazo.setPrefColumnCount(3);
        Label textoPlazo = texto("Plazo (3 a 18 meses)"), total = titulo("", 18);
        textoPlazo.visibleProperty().bind(forma.valueProperty().isEqualTo("CREDITO"));
        plazo.visibleProperty().bind(textoPlazo.visibleProperty());
        forma.setOnAction(e -> total.setText(""));
        Runnable[] refrescar = {null};
        refrescar[0] = () -> {
            items.getChildren().clear();
            if (carrito.isEmpty()) items.getChildren().add(suave("Tu carrito está vacío."));
            for (ItemCompra i : carrito) {
                Partido p = partidos.get(i.partidoCodigo);
                TextField nombre = new TextField(i.nombre), apellido = new TextField(i.apellido);
                nombre.setPromptText("Nombre de quien ocupa"); apellido.setPromptText("Apellido");
                nombre.textProperty().addListener((o, a, v) -> i.nombre = v);
                apellido.textProperty().addListener((o, a, v) -> i.apellido = v);
                Label d = texto((p == null ? i.partidoCodigo : p.local + " vs " + p.visitante + " (" + p.grupo + ")") + "\n" + i.asientoCodigo);
                d.setPrefWidth(360);
                items.getChildren().add(fila(d, nombre, apellido, boton("Quitar", () -> { carrito.remove(i); refrescar[0].run(); total.setText(""); })));
            }
        };
        alAbrir("Carrito", () -> {
            refrescar[0].run();
            if (carrito.isEmpty()) return;
            Set<String> codigos = new HashSet<>();
            carrito.forEach(i -> codigos.add(i.partidoCodigo));
            pedir(() -> {
                Set<String> libres = new HashSet<>();
                for (String p : codigos) api.asientos(p).stream().filter(Asiento::libre).forEach(a -> libres.add(a.codigo));
                return libres;
            }, libres -> { if (carrito.removeIf(i -> !libres.contains(i.asientoCodigo))) refrescar[0].run(); });
        });
        Button calcular = boton("Calcular total", () -> {
            String f = forma.getValue();
            List<ItemCompra> c = new ArrayList<>(carrito);
            pedir(() -> api.cotizar(c, f), t -> total.setText("Subtotal $" + Formato.dinero(t.subtotal) + "   Descuento $" + Formato.dinero(t.descuento)
                + "   IVA $" + Formato.dinero(t.iva) + "   TOTAL $" + Formato.dinero(t.total)));
        });
        Button comprar = new Button("Comprar");
        comprar.setOnAction(e -> {
            String f = forma.getValue();
            int m;
            try { m = Integer.parseInt(plazo.getText().trim()); } catch (NumberFormatException x) { m = 0; }
            int meses = m;
            List<ItemCompra> c = new ArrayList<>(carrito);
            comprar.setDisable(true);
            pedir(() -> {
                try { return api.comprar(c, f, meses); }
                catch (Api.Error x) { ResultadoCompra r = new ResultadoCompra(); r.mensaje = x.getMessage(); return r; }
            }, r -> {
                comprar.setDisable(false);
                aviso(r.mensaje);
                if (!r.ok) return;
                carrito.clear(); refrescar[0].run(); total.setText("Vea la factura en Mis compras.");
                if (r.codigoQr != null) { porPagar = r.factura.numero; pestanas.getSelectionModel().select(3); }
            });
        });
        return desplazable(columna(titulo("FACTURACIÓN", 22), items,
            fila(texto("Forma de pago"), forma, textoPlazo, plazo, calcular, comprar, boton("Vaciar", () -> { carrito.clear(); refrescar[0].run(); total.setText(""); })), total));
    }

    @SafeVarargs
    private static <T> TableView<T> tabla(List<T> filas, Map.Entry<String, java.util.function.Function<T, String>>... columnas) {
        TableView<T> t = new TableView<>(FXCollections.observableArrayList(filas));
        for (var c : columnas) {
            TableColumn<T, String> col = new TableColumn<>(c.getKey());
            col.setCellValueFactory(x -> new SimpleStringProperty(c.getValue().apply(x.getValue())));
            t.getColumns().add(col);
        }
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.setPrefHeight(60 + 27 * Math.min(filas.size(), 8));
        t.setMinHeight(Region.USE_PREF_SIZE);
        return t;
    }
    private static <T> Map.Entry<String, java.util.function.Function<T, String>> col(String n, java.util.function.Function<T, String> f) { return Map.entry(n, f); }

    private Node panelCompras() {
        FlowPane boletos = new FlowPane(12, 12);
        VBox detalle = new VBox(8);
        ScrollPane desplazamiento = desplazable(columna(fila(titulo("MIS COMPRAS", 22)), boletos, detalle));
        String[] elegida = {null};
        Runnable[] cargar = {null};
        cargar[0] = () -> pedir(api::misCompras, facturas -> {
            boletos.getChildren().clear();
            detalle.getChildren().clear();
            if (facturas.isEmpty()) boletos.getChildren().add(suave("Todavía no tiene compras."));
            for (Factura f : facturas) {
                for (LineaFactura l : f.lineas) {
                    Partido p = partidos.get(l.partidoCodigo);
                    HBox equipos = p == null ? fila(titulo(l.partido, 15)) : fila(bandera(p.local, 26), titulo(p.local, 15), titulo("VS", 15), bandera(p.visitante, 26), titulo(p.visitante, 15));
                    VBox b = new VBox(3, suave("#" + f.numero), equipos, suave(p == null ? "" : p.grupo + " · " + p.estadio), titulo("ASIENTO " + l.asiento, 17),
                        texto("Ocupa: " + l.ocupante), texto(l.localidad), suave(Formato.fecha(f.fecha) + " · " + f.formaPago + " · " + f.estado), titulo("$" + Formato.dinero(l.precio), 22));
                    b.getStyleClass().add("boleto"); b.setPrefWidth(330);
                    b.setOnMouseClicked(e -> { elegida[0] = f.numero; detalle(detalle, f, cargar[0]); Platform.runLater(() -> desplazamiento.setVvalue(1)); });
                    boletos.getChildren().add(b);
                }
                if (f.numero.equals(elegida[0])) detalle(detalle, f, cargar[0]);
            }
        });
        alAbrir("Mis compras", () -> { if (porPagar != null) { elegida[0] = porPagar; porPagar = null; } cargar[0].run(); });
        return desplazamiento;
    }

    private void detalle(VBox d, Factura f, Runnable actualizar) {
        d.getChildren().setAll(titulo(f.cliente + " compró · Factura " + f.numero, 18),
            texto(f.formaPago + " · " + f.estado + " · Subtotal $" + Formato.dinero(f.totales.subtotal) + " · Descuento $" + Formato.dinero(f.totales.descuento)
                + " · IVA $" + Formato.dinero(f.totales.iva) + " · TOTAL $" + Formato.dinero(f.totales.total)),
            tabla(f.lineas, col("Partido", (LineaFactura l) -> l.partido), col("Localidad", l -> l.localidad), col("Asiento", l -> l.asiento),
                col("Nombre de quien ocupa", l -> l.ocupante), col("Precio $", l -> Formato.dinero(l.precio))));
        ComboBox<String> moneda = new ComboBox<>(FXCollections.observableArrayList("USD", "EUR", "GBP", "MXN", "CAD"));
        moneda.getSelectionModel().selectFirst();
        Label convertido = texto("");
        d.getChildren().add(fila(texto("Total en"), moneda, boton("Convertir", () -> { String m = moneda.getValue(); pedir(() -> api.convertir(f.totales.total, m), r -> convertido.setText(r.mensaje)); }), convertido));
        if (f.estado.equals("PENDIENTE")) {
            ImageView qr = new ImageView();
            pedir(() -> api.qr(f.numero), png -> qr.setImage(new Image(new ByteArrayInputStream(png))));
            d.getChildren().addAll(texto("Falta pagar en efectivo: escanee el QR con el celular (misma red) y confirme en la caja."), qr,
                fila(boton("Abrir caja en este equipo", () -> pedir(() -> api.enlacePago(f.numero), getHostServices()::showDocument)), boton("Ya pagué, actualizar", actualizar)));
        }
        if (f.creditoCodigo > 0) {
            VBox amortizacion = new VBox(titulo("TABLA DE AMORTIZACIÓN", 16));
            d.getChildren().add(amortizacion);
            pedir(() -> api.amortizacion(f.creditoCodigo), cuotas -> amortizacion.getChildren().add(tabla(cuotas, col("# Cuota", (Cuota q) -> "" + q.numero),
                col("Valor", q -> Formato.dinero(q.valor)), col("Interés", q -> Formato.dinero(q.interes)), col("Capital", q -> Formato.dinero(q.capital)), col("Saldo", q -> Formato.dinero(q.saldo)))));
        }
        for (String codigo : f.lineas.stream().map(l -> l.partidoCodigo).distinct().toList()) {
            Partido p = partidos.get(codigo);
            if (p == null) continue;
            WebView w = mapa(m -> { });
            w.setPrefHeight(600); w.setMinHeight(600);
            d.getChildren().addAll(titulo(p.local + " vs " + p.visitante + " — " + p.grupo + " — " + p.estadio, 16), w);
            pedir(() -> api.asientos(codigo), a -> mostrar(w, Mapas.estadio(a, List.of())));
        }
    }

    private Node panelRutas(boolean alEstadio) {
        TextArea texto = new TextArea();
        texto.setEditable(false); texto.setPrefRowCount(8);
        List<Lugar> lugares = Lugares.todos(new ArrayList<>(partidos.values()));
        Lugar[] puntos = {null, null}; // origen, destino
        WebView[] web = {null};
        Consumer<List<Ruta>> dibujar = rutas -> mostrar(web[0], AJUSTE_MAPA + Mapas.navegador(lugares, puntos[0], puntos[1], rutas, alEstadio));
        web[0] = mapa(mensaje -> {
            double[] v = Arrays.stream(mensaje.substring(mensaje.lastIndexOf('/') + 1).split(",")).mapToDouble(Double::parseDouble).toArray();
            puntos[0] = new Lugar("Partida", v[0], v[1], false);
            puntos[1] = new Lugar("Destino", v[2], v[3], false);
            pedir(() -> api.rutas(v[0], v[1], v[2], v[3]), r -> {
                texto.setText(r.isEmpty() ? "No hay camino por carretera entre esos puntos."
                    : String.join("\n", r.stream().map(Ruta::toString).toList()) + "\n\nIndicaciones (ruta 1):\n" + String.join("\n", r.get(0).indicaciones));
                dibujar.accept(r);
            });
        });
        VBox.setVgrow(web[0], Priority.ALWAYS);
        if (!alEstadio) {
            dibujar.accept(List.of());
            return columna(suave("Elija partida y destino en el mapa (agencias EurekaBank en azul, estadios en morado)."), web[0], texto);
        }
        ComboBox<Partido> lista = new ComboBox<>(FXCollections.observableArrayList(partidos.values()));
        lista.setPrefWidth(620);
        lista.setOnAction(e -> {
            puntos[0] = null; puntos[1] = Lugares.estadio(lista.getValue()); texto.clear();
            dibujar.accept(List.of());
        });
        return columna(fila(texto("Partido"), lista), web[0], texto);
    }

    private Node panelAdmin() {
        ComboBox<String> tablas = new ComboBox<>();
        TableView<List<String>> vista = new TableView<>();
        GridPane formulario = new GridPane();
        formulario.setHgap(8); formulario.setVgap(6);
        List<TextInputControl> campos = new ArrayList<>();
        boolean[] nuevo = {true};
        Runnable limpiar = () -> {
            vista.getSelectionModel().clearSelection();
            campos.forEach(TextInputControl::clear);
            nuevo[0] = true;
            if (!campos.isEmpty()) campos.get(0).setEditable(true);
        };
        Runnable cargar = () -> {
            String t = tablas.getValue();
            if (t == null) return;
            pedir(() -> api.tabla(t), datos -> {
                vista.getColumns().clear(); formulario.getChildren().clear(); campos.clear();
                for (int i = 0; i < datos.columnas.size(); i++) {
                    int n = i;
                    String nombre = datos.columnas.get(i);
                    TableColumn<List<String>, String> c = new TableColumn<>(nombre);
                    c.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().get(n)));
                    vista.getColumns().add(c);
                    TextInputControl campo = nombre.equals("Clave") ? new PasswordField() : new TextField();
                    campos.add(campo);
                    formulario.addRow(i, texto(nombre), campo);
                }
                vista.setItems(FXCollections.observableArrayList(datos.filas));
                nuevo[0] = true;
            });
        };
        vista.getSelectionModel().selectedItemProperty().addListener((o, a, f) -> {
            if (f == null || f.size() != campos.size()) return;
            for (int i = 0; i < f.size(); i++) campos.get(i).setText(f.get(i));
            nuevo[0] = false;
            campos.get(0).setEditable(false);
        });
        tablas.setOnAction(e -> cargar.run());
        pedir(api::tablas, t -> tablas.getItems().setAll(t));
        Consumer<Resultado> informar = r -> { aviso(r.mensaje); cargar.run(); };
        Button guardar = boton("Guardar", () -> {
            String t = tablas.getValue();
            if (t == null) return;
            List<String> valores = campos.stream().map(TextInputControl::getText).toList();
            boolean n = nuevo[0];
            pedir(() -> api.guardar(t, valores, n), informar);
        });
        Button eliminar = boton("Eliminar", () -> {
            List<String> f = vista.getSelectionModel().getSelectedItem();
            if (f == null) return;
            Alert a = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar " + f.get(0) + "?", ButtonType.OK, ButtonType.CANCEL);
            a.setHeaderText(null);
            if (a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) { String t = tablas.getValue(); pedir(() -> api.eliminar(t, f.get(0)), informar); }
        });
        VBox.setVgrow(vista, Priority.ALWAYS);
        return columna(fila(texto("Tabla"), tablas, boton("Registrar nuevo", limpiar), guardar, eliminar), vista, desplazable(formulario));
    }

    private Node panelReporte() {
        ComboBox<Partido> lista = new ComboBox<>(FXCollections.observableArrayList(partidos.values()));
        lista.setPrefWidth(620);
        VBox resultado = new VBox(8);
        lista.setOnAction(e -> {
            Partido p = lista.getValue();
            pedir(() -> api.resumenVentas(p.codigo), r -> resultado.getChildren().setAll(texto("Partido: " + p.local + " vs " + p.visitante + "\nFecha: " + p.fecha()),
                tabla(r, col("Localidad", (ResumenVenta v) -> v.localidad), col("Vendidos", v -> "" + v.vendidos), col("Total recaudado", v -> "$" + Formato.dinero(v.total)))));
        });
        return columna(titulo("RESUMEN DE VENTAS DE UN PARTIDO", 18), fila(texto("Partido"), lista), resultado);
    }
}
