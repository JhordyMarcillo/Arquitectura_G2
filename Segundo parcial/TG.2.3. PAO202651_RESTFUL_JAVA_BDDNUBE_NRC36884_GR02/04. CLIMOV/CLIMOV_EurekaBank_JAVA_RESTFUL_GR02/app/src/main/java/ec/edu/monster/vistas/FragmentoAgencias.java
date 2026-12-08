package ec.edu.monster.vistas;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import ec.edu.monster.controladores.SesionApp;
import ec.edu.monster.modelos.DatosAgencia;
import ec.edu.monster.modelos.DatosRuta;
import ec.edu.monster.modelos.ExcepcionServicio;
import ec.edu.monster.modelos.Punto;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;

/** Mapa de agencias (Leaflet y OpenStreetMap) y rutas calculadas por el servidor. */
public class FragmentoAgencias extends Fragment {

    private static final String HTML = "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'>"
            + "<style>html,body,#m{height:100%;margin:0}</style></head><body><div id='m'></div>"
            + "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script><script>"
            + "var m=L.map('m').setView([-0.22,-78.49],11);"
            + "L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{attribution:'OpenStreetMap'}).addTo(m);"
            + "var o=L.circleMarker([-0.2201,-78.5123],{color:'red'}).addTo(m),c=[];"
            + "function agencia(lat,lon){L.marker([lat,lon]).addTo(m)}"
            + "function origen(lat,lon){o.setLatLng([lat,lon]);m.panTo([lat,lon])}"
            + "function ruta(p){c.forEach(function(x){m.removeLayer(x)});c=[L.polyline(p,{weight:6}).addTo(m)];m.fitBounds(c[0].getBounds())}"
            + "m.on('click',function(e){o.setLatLng(e.latlng);App.punto(e.latlng.lat,e.latlng.lng)});"
            + "</script></body></html>";

    private final List<DatosAgencia> agencias = new ArrayList<>();
    private double latitud = -0.2201;
    private double longitud = -78.5123;
    private WebView mapa;
    private Spinner lista;
    private LinearLayout rutas;
    private TextView estado;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    public View onCreateView(LayoutInflater inflador, ViewGroup contenedor, Bundle guardado) {
        ScrollView desplazamiento = new ScrollView(requireContext());
        LinearLayout pagina = new LinearLayout(requireContext());
        pagina.setOrientation(LinearLayout.VERTICAL);
        int margen = (int) (14 * getResources().getDisplayMetrics().density);
        pagina.setPadding(margen, margen, margen, margen);
        desplazamiento.addView(pagina);

        lista = new Spinner(requireContext());
        pagina.addView(lista);
        pagina.addView(boton("Usar mi ubicacion", this::ubicacion));
        pagina.addView(boton("Calcular rutas", this::calcular));
        estado = new TextView(requireContext());
        estado.setText("Toque el mapa para cambiar el punto de partida.");
        pagina.addView(estado);

        mapa = new WebView(requireContext());
        mapa.getSettings().setJavaScriptEnabled(true);
        mapa.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void punto(double lat, double lon) {
                latitud = lat;
                longitud = lon;
                estado.post(() -> estado.setText(String.format(Locale.ROOT, "Partida: %.4f, %.4f", lat, lon)));
            }
        }, "App");
        mapa.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView vista, String url) {
                cargarAgencias();
            }
        });
        mapa.loadDataWithBaseURL("https://eurekabank.local/", HTML, "text/html", "UTF-8", null);
        pagina.addView(mapa, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                (int) (360 * getResources().getDisplayMetrics().density)));

        rutas = new LinearLayout(requireContext());
        rutas.setOrientation(LinearLayout.VERTICAL);
        pagina.addView(rutas);
        return desplazamiento;
    }

    private void cargarAgencias() {
        SesionApp.ejecutar(() -> SesionApp.SERVICIO.listarAgencias(), r -> {
            if (getContext() == null) {
                return;
            }
            agencias.clear();
            agencias.addAll(r.agencias);
            List<String> nombres = new ArrayList<>();
            for (DatosAgencia a : agencias) {
                nombres.add(a.nombre);
                js("agencia(" + a.latitud + "," + a.longitud + ")");
            }
            lista.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, nombres));
        }, this::error);
    }

    private void ubicacion() {
        Context contexto = requireContext();
        if (contexto.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
            estado.setText("Conceda el permiso y presione otra vez.");
            return;
        }
        LocationManager gestor = (LocationManager) contexto.getSystemService(Context.LOCATION_SERVICE);
        Location posicion = null;
        for (String proveedor : gestor.getProviders(true)) {
            Location l = gestor.getLastKnownLocation(proveedor);
            if (l != null && (posicion == null || l.getAccuracy() < posicion.getAccuracy())) {
                posicion = l;
            }
        }
        if (posicion == null) {
            estado.setText("Ubicacion no disponible; toque el mapa.");
            return;
        }
        latitud = posicion.getLatitude();
        longitud = posicion.getLongitude();
        js("origen(" + latitud + "," + longitud + ")");
        estado.setText("Ubicacion obtenida.");
    }

    private void calcular() {
        int i = lista.getSelectedItemPosition();
        if (i < 0 || i >= agencias.size()) {
            return;
        }
        estado.setText("Calculando rutas...");
        SesionApp.ejecutar(() -> SesionApp.SERVICIO.calcularRutas(agencias.get(i).codigo, latitud, longitud), r -> {
            if (getContext() == null) {
                return;
            }
            rutas.removeAllViews();
            estado.setText(r.rutas.size() + " ruta(s). Toque una para verla.");
            for (DatosRuta ruta : r.rutas) {
                rutas.addView(boton("Ruta " + ruta.numero + " · " + ruta.distanciaTexto() + " · " + ruta.duracionTexto()
                        + (ruta.masRapida ? " · MAS RAPIDA" : "") + (ruta.masCorta ? " · MAS CORTA" : ""), () -> dibujar(ruta)));
            }
            TextView indicaciones = new TextView(getContext());
            for (DatosRuta ruta : r.rutas) {
                if (ruta.masRapida) {
                    dibujar(ruta);
                    indicaciones.setText("Indicaciones (mas rapida):\n" + String.join("\n", ruta.indicaciones));
                }
            }
            rutas.addView(indicaciones);
        }, this::error);
    }

    private void dibujar(DatosRuta ruta) {
        JSONArray puntos = new JSONArray();
        try {
            for (Punto p : ruta.trazado) {
                puntos.put(new JSONArray().put(p.latitud).put(p.longitud));
            }
        } catch (org.json.JSONException e) {
            return;
        }
        js("ruta(" + puntos + ")");
    }

    private void js(String codigo) {
        mapa.evaluateJavascript(codigo, null);
    }

    private Button boton(String texto, Runnable accion) {
        Button b = new Button(requireContext());
        b.setText(texto);
        b.setOnClickListener(v -> accion.run());
        return b;
    }

    private void error(ExcepcionServicio e) {
        if (getActivity() instanceof ActividadPrincipal principal && !principal.manejarSesion(e)) {
            estado.setText(e.getMessage());
        }
    }
}
