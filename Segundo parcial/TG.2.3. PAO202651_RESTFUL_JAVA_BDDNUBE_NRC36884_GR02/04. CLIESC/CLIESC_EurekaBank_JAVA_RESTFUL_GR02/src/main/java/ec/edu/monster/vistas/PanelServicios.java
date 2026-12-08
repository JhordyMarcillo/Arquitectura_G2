package ec.edu.monster.vistas;

import ec.edu.monster.Principal;
import ec.edu.monster.controladores.TareaServicio;
import ec.edu.monster.modelos.DatosComercio;
import ec.edu.monster.modelos.DatosPago;
import ec.edu.monster.modelos.RespuestaConversion;
import ec.edu.monster.utilidades.Formato;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Paginas de conversion de monedas, pago con QR e historial de pagos. */
public final class PanelServicios {

    private PanelServicios() {
    }

    // ------------------------------------------------------------------ comunes

    private static JPanel formulario(String titulo, Object... filas) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(java.awt.Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDE), BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 8, 0);
        panel.add(Tema.etiqueta(titulo, 16, java.awt.Font.BOLD, Tema.TEXTO), g);
        for (Object fila : filas) {
            g.gridy++;
            panel.add(fila instanceof String texto ? Tema.rotulo(texto) : (JComponent) fila, g);
        }
        return panel;
    }

    private static JLabel resultado() {
        JLabel r = Tema.etiqueta("El resultado aparecera aqui.", 14, java.awt.Font.PLAIN, Tema.TEXTO);
        r.setVerticalAlignment(JLabel.TOP);
        r.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        r.setOpaque(true);
        r.setBackground(java.awt.Color.WHITE);
        return r;
    }

    private static JPanel dosColumnas(JComponent izquierda, JComponent derecha) {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setOpaque(false);
        JPanel columna = new JPanel(new BorderLayout());
        columna.setOpaque(false);
        columna.add(izquierda, BorderLayout.NORTH);
        panel.add(columna);
        panel.add(derecha);
        return panel;
    }

    // ------------------------------------------------------------------ conversion

    public static JPanel conversion(VentanaPrincipal ventana) {
        JTextField monto = Tema.campo("0.00");
        JComboBox<String> de = new JComboBox<>();
        JComboBox<String> a = new JComboBox<>();
        JTextField cuenta = Tema.campo("8 digitos");
        JComboBox<String> saldoA = new JComboBox<>();
        JLabel salida = resultado();
        JButton convertir = Tema.botonPrimario("Convertir importe");
        JButton convertirSaldo = Tema.botonPrimario("Convertir saldo de la cuenta");

        TareaServicio.ejecutar(() -> Principal.SERVICIO.listarMonedas(), r -> {
            for (String m : r.monedas) {
                de.addItem(m);
                a.addItem(m);
                saldoA.addItem(m);
            }
            de.setSelectedItem("USD");
            a.setSelectedItem("EUR");
            saldoA.setSelectedItem("USD");
        }, ventana::manejarError);

        java.util.function.Consumer<RespuestaConversion> mostrar = r -> salida.setText("<html><h2>" + r.monto + " " + r.de + " = " + r.resultado
                + " " + r.a + "</h2>Tasa: 1 " + r.de + " = " + r.tasa + " " + r.a + "<br>Fecha: " + r.fecha + "<br>Fuente: Frankfurter</html>");
        convertir.addActionListener(e -> {
            BigDecimal valor = Formato.leerImporte(monto.getText());
            if (valor == null) {
                ventana.notificar("Ingrese un monto mayor a cero.", true);
                return;
            }
            TareaServicio.ejecutar(() -> Principal.SERVICIO.convertir((String) de.getSelectedItem(), (String) a.getSelectedItem(), valor), mostrar, ventana::manejarError);
        });
        convertirSaldo.addActionListener(e -> TareaServicio.ejecutar(
                () -> Principal.SERVICIO.convertirSaldo(cuenta.getText(), (String) saldoA.getSelectedItem()), mostrar, ventana::manejarError));

        return dosColumnas(formulario("Conversion de monedas", "MONTO", monto, "DE", de, "A", a, convertir,
                "CUENTA", cuenta, "CONVERTIR SU SALDO A", saldoA, convertirSaldo), salida);
    }

    // ------------------------------------------------------------------ pago con QR

    public static JPanel pagoQr(VentanaPrincipal ventana) {
        JComboBox<String> lista = new JComboBox<>();
        java.util.List<DatosComercio> comercios = new java.util.ArrayList<>();
        JLabel imagen = new JLabel("", JLabel.CENTER);
        JTextField codigo = Tema.campo("EUREKABANK|PAY|...");
        JTextField cuenta = Tema.campo("8 digitos");
        JPasswordField clave = Tema.campoClave("Clave de la cuenta");
        JTextField importe = Tema.campo("0.00");
        JButton pagar = Tema.botonPrimario("Pagar");
        JLabel salida = resultado();
        String[] idem = {UUID.randomUUID().toString()};

        TareaServicio.ejecutar(() -> Principal.SERVICIO.listarComercios(), r -> {
            comercios.addAll(r.comercios);
            r.comercios.forEach(c -> lista.addItem(c.nombre + " (" + c.moneda + ")"));
        }, ventana::manejarError);
        lista.addActionListener(e -> {
            int i = lista.getSelectedIndex();
            if (i < 0 || i >= comercios.size()) {
                return;
            }
            DatosComercio c = comercios.get(i);
            codigo.setText(c.contenido);
            TareaServicio.ejecutar(() -> Principal.SERVICIO.imagenQr(c.token), bytes -> {
                try {
                    imagen.setIcon(new ImageIcon(ImageIO.read(new ByteArrayInputStream(bytes)).getScaledInstance(180, 180, java.awt.Image.SCALE_FAST)));
                } catch (IOException ex) {
                    ventana.notificar("No se pudo mostrar el QR.", true);
                }
            }, ventana::manejarError);
        });
        pagar.addActionListener(e -> {
            BigDecimal valor = Formato.leerImporte(importe.getText());
            if (valor == null || codigo.getText().isBlank() || !Formato.esCuenta(cuenta.getText())) {
                ventana.notificar("Revise el codigo, la cuenta (8 digitos) y el importe.", true);
                return;
            }
            String pin = new String(clave.getPassword());
            pagar.setEnabled(false);
            TareaServicio.ejecutar(() -> Principal.SERVICIO.pagarConQr(codigo.getText().trim(), cuenta.getText().trim(), pin, valor, idem[0]), r -> {
                pagar.setEnabled(true);
                idem[0] = UUID.randomUUID().toString();
                salida.setText("<html><h2>" + r.getMensaje() + "</h2>Referencia: " + r.pago.referencia + "<br>Comercio: " + r.pago.comercio
                        + "<br>Cuenta: " + r.pago.cuentaOrigen + "<br>Importe: " + r.pago.importe + " " + r.pago.moneda
                        + "<br>Nuevo saldo: " + r.saldo + "<br>Fecha: " + r.pago.fecha + "</html>");
                importe.setText("");
                clave.setText("");
            }, error -> {
                pagar.setEnabled(true);
                ventana.manejarError(error);
            });
        });
        JPanel derecha = new JPanel(new BorderLayout(0, 12));
        derecha.setOpaque(false);
        derecha.add(imagen, BorderLayout.NORTH);
        derecha.add(salida, BorderLayout.CENTER);
        return dosColumnas(formulario("Pagar con QR", "COMERCIO", lista, "CODIGO DEL QR", codigo, "CUENTA DE ORIGEN", cuenta,
                "CLAVE", clave, "IMPORTE", importe, pagar), derecha);
    }

    // ------------------------------------------------------------------ historial

    public static JPanel pagos(VentanaPrincipal ventana) {
        DefaultTableModel modelo = new DefaultTableModel(new String[]{"Referencia", "Fecha", "Comercio", "Cuenta", "Importe", "Moneda", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        JTextField cuenta = Tema.campo("Cuenta (opcional)");
        JButton consultar = Tema.botonPrimario("Consultar");
        Runnable cargar = () -> TareaServicio.ejecutar(() -> Principal.SERVICIO.listarPagos(cuenta.getText()), r -> {
            modelo.setRowCount(0);
            for (DatosPago p : r.pagos) {
                modelo.addRow(new Object[]{p.referencia, p.fecha, p.comercio, p.cuentaOrigen, p.importe, p.moneda, p.estado});
            }
        }, ventana::manejarError);
        consultar.addActionListener(e -> cargar.run());
        cargar.run();

        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setOpaque(false);
        barra.add(cuenta, BorderLayout.CENTER);
        barra.add(consultar, BorderLayout.EAST);
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);
        panel.add(barra, BorderLayout.NORTH);
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setPreferredSize(new java.awt.Dimension(600, 440));
        panel.add(desplazamiento, BorderLayout.CENTER);
        return panel;
    }
}
