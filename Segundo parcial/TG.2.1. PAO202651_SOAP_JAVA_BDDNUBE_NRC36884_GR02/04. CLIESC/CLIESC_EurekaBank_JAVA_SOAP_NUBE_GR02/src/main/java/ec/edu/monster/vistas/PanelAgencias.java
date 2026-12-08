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
        combo.addActionListener(e -> mapa.repaint());
        TareaServicio.ejecutar(() -> Principal.SERVICIO.listarAgencias(), r -> {
            agencias.addAll(r.agencias);
            r.agencias.forEach(a -> combo.addItem(a.nombre));
            mapa.repaint();
        }, ventana::manejarError);
    }

    private void calcular() {
        int i = combo.getSelectedIndex();
        if (i < 0) {
            return;
        }
        estado.setText("Calculando rutas con OSRM...");
        TareaServicio.ejecutar(() -> Principal.SERVICIO.calcularRutas(agencias.get(i).codigo, mapa.latitud, mapa.longitud), r -> {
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
                    longitud = lonDe(x(centroLon) - getWidth() / 2.0 + e.getX());
                    latitud = latDe(y(centroLat) - getHeight() / 2.0 + e.getY());
                    estado.setText(String.format("Partida: %.4f, %.4f", latitud, longitud));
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
                boolean activa = combo.getSelectedIndex() >= 0 && agencias.get(combo.getSelectedIndex()) == a;
                marca(g2, x(a.longitud) - izquierda, y(a.latitud) - arriba, activa ? new Color(0xD97706) : new Color(0x1D4ED8));
            }
            marca(g2, x(longitud) - izquierda, y(latitud) - arriba, new Color(0xDC2626));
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
