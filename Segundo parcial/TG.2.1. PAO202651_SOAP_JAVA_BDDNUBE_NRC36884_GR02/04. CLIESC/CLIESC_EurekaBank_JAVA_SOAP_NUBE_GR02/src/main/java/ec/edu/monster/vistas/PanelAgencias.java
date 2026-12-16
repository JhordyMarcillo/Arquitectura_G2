package ec.edu.monster.vistas;

import ec.edu.monster.Principal;
import ec.edu.monster.controladores.TareaServicio;
import ec.edu.monster.modelos.DatosAgencia;
import ec.edu.monster.modelos.DatosRuta;
import ec.edu.monster.modelos.Punto;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/** Agencias en un mapa de OpenStreetMap y rutas calculadas por el servidor (OSRM). Un clic fija el punto de partida. */
public class PanelAgencias extends JPanel {

    private static final Color[] COLORES = {new Color(0x1D4ED8), new Color(0x059669), new Color(0xDC2626), new Color(0xD97706)};

    private final VentanaPrincipal ventana;
    private final List<DatosAgencia> agencias = new ArrayList<>();
    private final JComboBox<String> combo = new JComboBox<>();
    private final JComboBox<String> criterio = new JComboBox<>(new String[]{"Mas rapida", "Mas corta"});
    private final JList<String> lista = new JList<>();
    private final JTextArea indicaciones = new JTextArea(8, 20);
    private final JLabel estado = new JLabel("Haga clic en el mapa para cambiar el punto de partida.");
    private final Mapa mapa = new Mapa();
    private List<DatosRuta> rutas = new ArrayList<>();
    private static final String LIBRE = "Otro destino (clic en el mapa)";
    private final JButton recorrido = new JButton("Iniciar recorrido");
    private final JLabel avance = new JLabel(" ");
    private double[] destino;
    private double[] posicion;

    public PanelAgencias(VentanaPrincipal ventana) {
        super(new BorderLayout(16, 12));
        this.ventana = ventana;
        setOpaque(false);

        JButton calcular = Tema.botonPrimario("Calcular rutas");
        JPanel controles = new JPanel(new GridLayout(0, 1, 0, 8));
        controles.setOpaque(false);
        controles.add(Tema.rotulo("AGENCIA"));
        controles.add(combo);
        controles.add(Tema.rotulo("MEJOR RUTA SEGUN"));
        controles.add(criterio);
        controles.add(calcular);
        controles.add(estado);
        controles.add(recorrido);
        controles.add(avance);
        recorrido.addActionListener(e -> alternarRecorrido());

        JPanel izquierda = new JPanel(new BorderLayout(0, 8));
        izquierda.setOpaque(false);
        izquierda.setPreferredSize(new Dimension(320, 520));
        izquierda.add(controles, BorderLayout.NORTH);
        izquierda.add(new JScrollPane(lista), BorderLayout.CENTER);

        indicaciones.setEditable(false);
        add(izquierda, BorderLayout.WEST);
        add(mapa, BorderLayout.CENTER);
        add(new JScrollPane(indicaciones), BorderLayout.SOUTH);

        calcular.addActionListener(e -> calcular());
        lista.addListSelectionListener(e -> seleccionar(lista.getSelectedIndex()));
        criterio.addActionListener(e -> mejor());
        combo.addActionListener(e -> {
            limpiarRutas();
            if (destinoLibre()) {
                estado.setText("Haga clic en el mapa para marcar la llegada.");
            }
        });
        TareaServicio.ejecutar(() -> Principal.SERVICIO.listarAgencias(), r -> {
            agencias.addAll(r.agencias);
            r.agencias.forEach(a -> combo.addItem(a.nombre));
            combo.addItem(LIBRE);
            mapa.repaint();
        }, ventana::manejarError);
    }

    private void calcular() {
        int i = combo.getSelectedIndex();
        if (i < 0) {
            return;
        }
        if (destinoLibre() && destino == null) {
            estado.setText("Haga clic en el mapa para marcar la llegada.");
            return;
        }
        String codigo = destinoLibre()
                ? String.format(java.util.Locale.ROOT, "PUNTO:%.6f,%.6f", destino[0], destino[1])
                : agencias.get(i).codigo;
        terminarRecorrido();
        estado.setText("Calculando rutas con OSRM...");
        TareaServicio.ejecutar(() -> Principal.SERVICIO.calcularRutas(codigo, mapa.latitud, mapa.longitud), r -> {
            rutas = r.rutas;
            lista.setListData(rutas.stream().map(x -> "Ruta " + x.numero + " · " + x.distanciaTexto() + " · " + x.duracionTexto()
                    + (x.masRapida ? " [RAPIDA]" : "") + (x.masCorta ? " [CORTA]" : "")).toArray(String[]::new));
            estado.setText(rutas.size() + " ruta(s) calculadas.");
            mejor();
        }, error -> {
            estado.setText(error.getMessage());
            ventana.manejarError(error);
        });
    }

    private boolean destinoLibre() {
        return LIBRE.equals(combo.getSelectedItem());
    }

    private void limpiarRutas() {
        terminarRecorrido();
        rutas = new ArrayList<>();
        lista.setListData(new String[0]);
        indicaciones.setText("");
        mapa.repaint();
    }

    private void alternarRecorrido() {
        if (posicion != null) {
            terminarRecorrido();
            return;
        }
        if (lista.getSelectedIndex() < 0) {
            estado.setText("Primero calcule las rutas.");
            return;
        }
        recorrido.setText("Detener recorrido");
        avanzar(mapa.latitud, mapa.longitud);
    }

    private void terminarRecorrido() {
        posicion = null;
        recorrido.setText("Iniciar recorrido");
        avance.setText(" ");
        mapa.repaint();
    }

    /** Cuanto falta por la ruta elegida desde la posicion (clic en el mapa durante el recorrido). */
    private void avanzar(double lat, double lon) {
        int e = lista.getSelectedIndex();
        if (e < 0 || e >= rutas.size() || rutas.get(e).trazado.size() < 2) {
            return;
        }
        posicion = new double[]{lat, lon};
        DatosRuta ruta = rutas.get(e);
        List<Punto> t = ruta.trazado;
        double k = Math.cos(Math.toRadians(lat));
        double mejor = Double.MAX_VALUE;
        double pLat = 0;
        double pLon = 0;
        int tramo = 0;
        for (int i = 0; i + 1 < t.size(); i++) {
            Punto a = t.get(i);
            Punto b = t.get(i + 1);
            double dx = (b.longitud - a.longitud) * k;
            double dy = b.latitud - a.latitud;
            double largo = dx * dx + dy * dy;
            double u = largo == 0 ? 0 : Math.max(0, Math.min(1, ((lon - a.longitud) * k * dx + (lat - a.latitud) * dy) / largo));
            double la = a.latitud + u * (b.latitud - a.latitud);
            double lo = a.longitud + u * (b.longitud - a.longitud);
            double d = metros(lat, lon, la, lo);
            if (d < mejor) {
                mejor = d;
                tramo = i;
                pLat = la;
                pLon = lo;
            }
        }
        Punto fin = t.get(t.size() - 1);
        if (metros(lat, lon, fin.latitud, fin.longitud) < 40) {
            avance.setText("Ha llegado a su destino.");
        } else {
            double resto = mejor + metros(pLat, pLon, t.get(tramo + 1).latitud, t.get(tramo + 1).longitud);
            for (int j = tramo + 1; j + 1 < t.size(); j++) {
                resto += metros(t.get(j).latitud, t.get(j).longitud, t.get(j + 1).latitud, t.get(j + 1).longitud);
            }
            double min = ruta.distanciaMetros > 0 ? ruta.duracionSegundos * resto / ruta.distanciaMetros / 60 : 0;
            avance.setText("Faltan " + (resto >= 1000 ? String.format("%.1f km", resto / 1000) : Math.round(resto) + " m")
                    + " (aprox. " + Math.round(min) + " min)");
        }
        mapa.repaint();
    }

    private static double metros(double la1, double lo1, double la2, double lo2) {
        double x = Math.toRadians(lo2 - lo1) * Math.cos(Math.toRadians((la1 + la2) / 2));
        double y = Math.toRadians(la2 - la1);
        return Math.sqrt(x * x + y * y) * 6371000;
    }

    private void mejor() {
        for (int i = 0; i < rutas.size(); i++) {
            if (criterio.getSelectedIndex() == 1 ? rutas.get(i).masCorta : rutas.get(i).masRapida) {
                lista.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionar(int i) {
        if (i < 0 || i >= rutas.size()) {
            return;
        }
        StringBuilder texto = new StringBuilder();
        int n = 1;
        for (String paso : rutas.get(i).indicaciones) {
            texto.append(n++).append(". ").append(paso).append('\n');
        }
        indicaciones.setText(texto.toString());
        indicaciones.setCaretPosition(0);
        mapa.repaint();
    }

    /** Mapa de teselas de OpenStreetMap dibujado con Java2D (zoom con la rueda). */
    private class Mapa extends JPanel {

        private final Map<String, BufferedImage> teselas = new HashMap<>();
        private final ExecutorService descargas = Executors.newFixedThreadPool(2, r -> {
            Thread t = new Thread(r, "teselas");
            t.setDaemon(true);
            return t;
        });
        private double latitud = -0.2201;
        private double longitud = -78.5123;
        private int zoom = 12;
        private final double centroLat = -0.2300;
        private final double centroLon = -78.4800;

        Mapa() {
            setPreferredSize(new Dimension(600, 520));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    double lon = lonDe(x(centroLon) - getWidth() / 2.0 + e.getX());
                    double lat = latDe(y(centroLat) - getHeight() / 2.0 + e.getY());
                    if (posicion != null) {
                        avanzar(lat, lon);
                    } else if (destinoLibre()) {
                        limpiarRutas();
                        destino = new double[]{lat, lon};
                        estado.setText(String.format("Llegada: %.4f, %.4f", lat, lon));
                    } else {
                        limpiarRutas();
                        longitud = lon;
                        latitud = lat;
                        estado.setText(String.format("Partida: %.4f, %.4f", latitud, longitud));
                    }
                    repaint();
                }
            });
            addMouseWheelListener(e -> {
                zoom = Math.max(10, Math.min(16, zoom - e.getWheelRotation()));
                repaint();
            });
        }

        private double x(double lon) {
            return (lon + 180) / 360 * 256 * (1 << zoom);
        }

        private double y(double lat) {
            double r = Math.toRadians(lat);
            return (1 - Math.log(Math.tan(r) + 1 / Math.cos(r)) / Math.PI) / 2 * 256 * (1 << zoom);
        }

        private double lonDe(double x) {
            return x / (256.0 * (1 << zoom)) * 360 - 180;
        }

        private double latDe(double y) {
            return Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * y / (256.0 * (1 << zoom))))));
        }

        private BufferedImage tesela(int z, int tx, int ty) {
            String clave = z + "/" + tx + "/" + ty;
            if (!teselas.containsKey(clave)) {
                teselas.put(clave, null);
                descargas.submit(() -> {
                    try {
                        URLConnection c = new URL("https://tile.openstreetmap.org/" + clave + ".png").openConnection();
                        c.setRequestProperty("User-Agent", "EurekaBankEscritorio/1.0 (proyecto academico)");
                        BufferedImage imagen = ImageIO.read(c.getInputStream());
                        SwingUtilities.invokeLater(() -> {
                            teselas.put(clave, imagen);
                            repaint();
                        });
                    } catch (java.io.IOException e) {
                        // sin conexion al mapa: se dibujan solo las rutas y agencias
                    }
                });
            }
            return teselas.get(clave);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double izquierda = x(centroLon) - getWidth() / 2.0;
            double arriba = y(centroLat) - getHeight() / 2.0;
            for (int tx = (int) (izquierda / 256); tx <= (int) ((izquierda + getWidth()) / 256); tx++) {
                for (int ty = (int) (arriba / 256); ty <= (int) ((arriba + getHeight()) / 256); ty++) {
                    BufferedImage imagen = tesela(zoom, tx, ty);
                    if (imagen != null) {
                        g2.drawImage(imagen, (int) (tx * 256 - izquierda), (int) (ty * 256 - arriba), null);
                    }
                }
            }
            int elegida = lista.getSelectedIndex();
            for (int i = 0; i < rutas.size(); i++) {
                if (i != elegida) {
                    trazar(g2, rutas.get(i), COLORES[i % 4], 3, izquierda, arriba);
                }
            }
            if (elegida >= 0 && elegida < rutas.size()) {
                trazar(g2, rutas.get(elegida), COLORES[elegida % 4], 7, izquierda, arriba);
            }
            for (DatosAgencia a : agencias) {
                int s = combo.getSelectedIndex();
                boolean activa = s >= 0 && s < agencias.size() && agencias.get(s) == a;
                marca(g2, x(a.longitud) - izquierda, y(a.latitud) - arriba, activa ? new Color(0xD97706) : new Color(0x1D4ED8));
            }
            marca(g2, x(longitud) - izquierda, y(latitud) - arriba, new Color(0xDC2626));
            if (destino != null && destinoLibre()) {
                marca(g2, x(destino[1]) - izquierda, y(destino[0]) - arriba, new Color(0x7C3AED));
            }
            if (posicion != null) {
                marca(g2, x(posicion[1]) - izquierda, y(posicion[0]) - arriba, new Color(0x16A34A));
            }
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("(c) colaboradores de OpenStreetMap", 8, getHeight() - 8);
            g2.dispose();
        }

        private void trazar(Graphics2D g2, DatosRuta ruta, Color color, int grosor, double izquierda, double arriba) {
            Path2D camino = new Path2D.Double();
            boolean primero = true;
            for (Punto p : ruta.trazado) {
                if (primero) {
                    camino.moveTo(x(p.longitud) - izquierda, y(p.latitud) - arriba);
                    primero = false;
                } else {
                    camino.lineTo(x(p.longitud) - izquierda, y(p.latitud) - arriba);
                }
            }
            g2.setColor(color);
            g2.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(camino);
        }

        private void marca(Graphics2D g2, double px, double py, Color color) {
            g2.setColor(Color.WHITE);
            g2.fillOval((int) px - 9, (int) py - 9, 18, 18);
            g2.setColor(color);
            g2.fillOval((int) px - 6, (int) py - 6, 12, 12);
        }
    }
}
