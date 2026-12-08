package ec.edu.monster.vistas;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import ec.edu.monster.controladores.SesionApp;
import ec.edu.monster.modelos.DatosComercio;
import ec.edu.monster.modelos.DatosPago;
import ec.edu.monster.modelos.ExcepcionServicio;
import ec.edu.monster.modelos.RespuestaConversion;
import ec.edu.monster.utilidades.Formato;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Conversion de monedas, pago con QR e historial de pagos. */
public class FragmentoServicios extends Fragment {

    private LinearLayout pagina;
    private TextView salida;
    private String clave = UUID.randomUUID().toString();

    @Override
    public View onCreateView(LayoutInflater inflador, ViewGroup contenedor, Bundle estado) {
        ScrollView desplazamiento = new ScrollView(requireContext());
        pagina = new LinearLayout(requireContext());
        pagina.setOrientation(LinearLayout.VERTICAL);
        int margen = (int) (18 * getResources().getDisplayMetrics().density);
        pagina.setPadding(margen, margen, margen, margen);
        desplazamiento.addView(pagina);

        salida = texto("");
        conversion();
        pagoQr();
        historial();
        pagina.addView(salida);
        return desplazamiento;
    }

    private void conversion() {
        titulo("Conversion de monedas");
        EditText monto = campo("Monto", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        Spinner de = lista();
        Spinner a = lista();
        EditText cuenta = campo("Cuenta (para convertir su saldo)", InputType.TYPE_CLASS_NUMBER);
        SesionApp.ejecutar(() -> SesionApp.SERVICIO.listarMonedas(), r -> {
            llenar(de, r.monedas);
            llenar(a, r.monedas);
            de.setSelection(r.monedas.indexOf("USD"));
            a.setSelection(r.monedas.indexOf("EUR"));
        }, this::error);
        boton("Convertir monto", () -> {
            BigDecimal valor = Formato.leerImporte(monto.getText().toString());
            if (valor == null || de.getSelectedItem() == null) {
                salida.setText("Ingrese un monto mayor a cero.");
                return;
            }
            SesionApp.ejecutar(() -> SesionApp.SERVICIO.convertir(de.getSelectedItem().toString(), a.getSelectedItem().toString(), valor),
                    this::mostrar, this::error);
        });
        boton("Convertir saldo de la cuenta", () -> {
            if (a.getSelectedItem() != null) {
                SesionApp.ejecutar(() -> SesionApp.SERVICIO.convertirSaldo(cuenta.getText().toString(), a.getSelectedItem().toString()),
                        this::mostrar, this::error);
            }
        });
    }

    private void mostrar(RespuestaConversion r) {
        salida.setText(r.monto + " " + r.de + " = " + r.resultado + " " + r.a + "\nTasa: " + r.tasa + " (" + r.fecha + ", Frankfurter)");
    }

    private void pagoQr() {
        titulo("Pagar con QR");
        Spinner comercios = lista();
        List<DatosComercio> datos = new ArrayList<>();
        ImageView imagen = new ImageView(requireContext());
        imagen.setAdjustViewBounds(true);
        imagen.setMaxHeight(500);
        pagina.addView(imagen);
        EditText codigo = campo("Codigo del QR", InputType.TYPE_CLASS_TEXT);
        boton("Usar el comercio elegido", () -> {
            int i = comercios.getSelectedItemPosition();
            if (i < 0 || i >= datos.size()) {
                return;
            }
            codigo.setText(datos.get(i).contenido);
            SesionApp.ejecutar(() -> SesionApp.SERVICIO.imagenQr(datos.get(i).token),
                    bytes -> imagen.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.length)), this::error);
        });
        EditText cuenta = campo("Cuenta de origen", InputType.TYPE_CLASS_NUMBER);
        EditText pin = campo("Clave de la cuenta", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        EditText importe = campo("Importe", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        SesionApp.ejecutar(() -> SesionApp.SERVICIO.listarComercios(), r -> {
            datos.addAll(r.comercios);
            List<String> nombres = new ArrayList<>();
            for (DatosComercio c : r.comercios) {
                nombres.add(c.nombre + " (" + c.moneda + ")");
            }
            llenar(comercios, nombres);
        }, this::error);
        boton("Pagar", () -> {
            BigDecimal valor = Formato.leerImporte(importe.getText().toString());
            if (valor == null || codigo.getText().length() == 0) {
                salida.setText("Revise el codigo y el importe.");
                return;
            }
            SesionApp.ejecutar(() -> SesionApp.SERVICIO.pagarConQr(codigo.getText().toString(), cuenta.getText().toString(),
                    pin.getText().toString(), valor, clave), r -> {
                clave = UUID.randomUUID().toString();
                salida.setText(r.getMensaje() + "\nReferencia: " + r.pago.referencia + "\n" + r.pago.comercio + ": " + r.pago.importe
                        + " " + r.pago.moneda + "\nNuevo saldo: " + r.saldo);
                importe.setText("");
                pin.setText("");
            }, this::error);
        });
    }

    private void historial() {
        titulo("Mis pagos");
        boton("Consultar pagos", () -> SesionApp.ejecutar(() -> SesionApp.SERVICIO.listarPagos(""), r -> {
            StringBuilder texto = new StringBuilder(r.pagos.isEmpty() ? "Todavia no hay pagos." : "");
            for (DatosPago p : r.pagos) {
                texto.append(p.fecha).append("  ").append(p.comercio).append("  ").append(p.importe).append(' ').append(p.moneda)
                        .append('\n').append(p.referencia).append("\n\n");
            }
            salida.setText(texto.toString());
        }, this::error));
    }

    // ------------------------------------------------------------------ controles

    private void error(ExcepcionServicio e) {
        if (getActivity() instanceof ActividadPrincipal principal && !principal.manejarSesion(e)) {
            salida.setText(e.getMessage());
        }
    }

    private TextView texto(String valor) {
        TextView t = new TextView(requireContext());
        t.setText(valor);
        t.setTextSize(15);
        t.setPadding(0, 24, 0, 24);
        return t;
    }

    private void titulo(String valor) {
        TextView t = texto(valor);
        t.setTextSize(20);
        pagina.addView(t);
    }

    private EditText campo(String pista, int tipo) {
        EditText e = new EditText(requireContext());
        e.setHint(pista);
        e.setInputType(tipo);
        pagina.addView(e);
        return e;
    }

    private Spinner lista() {
        Spinner s = new Spinner(requireContext());
        pagina.addView(s);
        return s;
    }

    private void llenar(Spinner s, List<String> valores) {
        if (getContext() != null) {
            s.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, valores));
        }
    }

    private void boton(String valor, Runnable accion) {
        Button b = new Button(requireContext());
        b.setText(valor);
        b.setOnClickListener(v -> {
            accion.run();
        });
        pagina.addView(b);
    }
}
