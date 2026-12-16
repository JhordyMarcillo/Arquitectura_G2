package ec.edu.monster.comun;

import com.google.gson.Gson;
import ec.edu.monster.comun.Lugares.Lugar;
import ec.edu.monster.comun.Modelos.Asiento;
import ec.edu.monster.comun.Modelos.Ruta;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Mashups graficos en HTML, comunes a web, escritorio y movil. Un clic avisa al contenedor:
 * web define window.alSeleccionar / alElegirRuta; Android intercepta la URL; escritorio (JavaFX) usa alert.
 */
public final class Mapas {
    private static final String AVISAR = "function avisar(f,u,v){if(window[f])window[f](v);else if(/Android/.test(navigator.userAgent))location.href=u+v;else alert(u+v);}";

    public static String escapar(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private record Zona(int x, int y, int w, int h, int col, String titulo) { }

    /** Estadio en SVG con asientos numerados y la lista de quien ocupa cada uno. */
    public static String estadio(List<Asiento> asientos, Collection<String> seleccionados) {
        StringBuilder s = new StringBuilder("<svg xmlns='http://www.w3.org/2000/svg' viewBox='35 0 600 412' style='width:100%;max-width:860px;display:block;margin:auto;background:#10203f;border-radius:12px;font-family:sans-serif;cursor:pointer'>");
        for (int[] r : new int[][] {{166, 2, 308, 108}, {166, 309, 308, 102}, {38, 100, 118, 58}, {38, 232, 118, 58}, {483, 100, 146, 205}})
            s.append("<rect x='" + r[0] + "' y='" + r[1] + "' width='" + r[2] + "' height='" + r[3] + "' rx='9' fill='#1b3263' stroke='#34508c'/>");
        s.append("<rect x='170' y='115' width='300' height='190' rx='6' fill='#2e7d32'/><g fill='none' stroke='#e8f5e9' stroke-width='1.5'><rect x='178' y='123' width='284' height='174'/><line x1='320' y1='123' x2='320' y2='297'/><circle cx='320' cy='210' r='32'/>"
            + "<rect x='178' y='165' width='42' height='90'/><rect x='420' y='165' width='42' height='90'/><rect x='178' y='188' width='16' height='44'/><rect x='446' y='188' width='16' height='44'/></g>");
        Map<Character, Zona> zonas = Map.of('4', new Zona(173, 18, 21, 17, 14, "General Norte"), '5', new Zona(173, 322, 21, 17, 14, "General Sur"),
            '1', new Zona(45, 118, 21, 17, 5, "Palco Norte"), '2', new Zona(45, 250, 21, 17, 5, "Palco Sur"), '3', new Zona(490, 118, 27, 13, 5, "Tribuna Lateral"));
        for (Zona z : zonas.values()) s.append("<text x='" + z.x() + "' y='" + (z.y() - 5) + "' font-size='11' font-weight='bold' fill='#e6c15a'>" + z.titulo() + "</text>");
        List<Asiento> orden = new ArrayList<>(asientos);
        orden.sort(Comparator.comparing((Asiento a) -> a.localidadCodigo).thenComparing(a -> a.fila).thenComparingInt(a -> a.numero));
        String localidad = null; int i = 0;
        for (Asiento a : orden) {
            if (!a.localidadCodigo.equals(localidad)) { localidad = a.localidadCodigo; i = 0; }
            Zona z = zonas.get(localidad.charAt(localidad.length() - 1));
            int x = z.x() + (i % z.col()) * z.w(), y = z.y() + (i / z.col()) * z.h(); i++;
            String color = !a.libre() ? "#6b7280" : seleccionados.contains(a.codigo) ? "#f9a825" : "#43a047";
            String info = escapar(a.localidad + " " + a.nombreCorto() + " $" + Formato.dinero(a.precio) + (a.libre() ? " - libre"
                : a.factura == null ? " - comprado" : " - ocupa: " + a.ocupante + " | compro: " + a.comprador + " | " + a.factura));
            s.append("<rect x='" + x + "' y='" + y + "' width='" + (z.w() - 3) + "' height='" + (z.h() - 3) + "' rx='2' fill='" + color + "' data-c='" + a.codigo + "' data-l='" + (a.libre() ? 1 : 0) + "' data-i='" + info + "'><title>" + info + "</title></rect>");
            s.append("<text x='" + (x + (z.w() - 3) / 2.0) + "' y='" + (y + (z.h() - 3) / 2.0 + 2.3) + "' font-size='6.5' font-weight='bold' text-anchor='middle' fill='#fff' pointer-events='none'>" + a.nombreCorto() + "</text>");
        }
        s.append("</svg><div id='info' style='font:13px sans-serif;min-height:36px;padding:8px;text-align:center;background:#10203f;color:#e8edf7'>"
            + "<span style='color:#43a047'>&#9632;</span> Disponible &nbsp; <span style='color:#6b7280'>&#9632;</span> Ocupado &nbsp; <span style='color:#f9a825'>&#9632;</span> Seleccionado</div>");
        if (orden.stream().anyMatch(a -> !a.libre())) {
            s.append("<div style='font:13px sans-serif;background:#10203f;color:#e8edf7;padding:10px;border-radius:10px;margin-top:6px'><b style='color:#e6c15a'>Quién ocupa cada asiento</b><div style='display:flex;flex-wrap:wrap;gap:6px;margin-top:6px'>");
            for (Asiento a : orden) if (!a.libre())
                s.append("<span style='background:#1b3263;border:1px solid #34508c;border-radius:8px;padding:4px 9px'><b style='color:#e6c15a'>" + a.nombreCorto() + "</b> "
                    + escapar(a.ocupante == null || a.ocupante.trim().isEmpty() ? "comprado" : a.ocupante) + " <span style='color:#8fa0c2'>· " + escapar(a.localidad) + "</span></span>");
            s.append("</div></div>");
        }
        s.append("<script>" + AVISAR + "document.querySelector('svg').addEventListener('click',function(e){var r=e.target;if(!r.getAttribute('data-c'))return;"
            + "document.getElementById('info').textContent=r.getAttribute('data-i');if(r.getAttribute('data-l')!='1')return;"
            + "r.setAttribute('fill',r.getAttribute('fill')=='#f9a825'?'#43a047':'#f9a825');avisar('alSeleccionar','https://asiento.local/',r.getAttribute('data-c'));});</script>");
        return s.toString();
    }

    public static String pagina(String cuerpo) {
        return "<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'></head><body style='margin:0;background:#10203f'>" + cuerpo + "</body></html>";
    }

    /** Mapa de rutas (Leaflet + OSRM): los puntos se eligen con clic y avisa "lat1,lon1,lat2,lon2". */
    public static String navegador(List<Lugar> lugares, Lugar origen, Lugar destino, List<Ruta> rutas, boolean destinoFijo) {
        StringBuilder s = new StringBuilder("<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'><script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script><div style='font:14px sans-serif;color:#111;background:#fff;padding:4px'>");
        s.append(destinoFijo ? "Haga clic en el mapa para elegir su <b>punto de partida</b>."
            : "Elija en el mapa: <label><input type='radio' name='modo' value='o' checked> Partida</label> <label><input type='radio' name='modo' value='d'> Destino</label>");
        List<Object> puntos = new ArrayList<>();
        for (Lugar l : lugares) puntos.add(Map.of("n", l.nombre, "p", new double[] {l.latitud, l.longitud}, "a", l.agencia));
        s.append("</div><div id='m' style='height:380px'></div><script>" + AVISAR + "var o=" + punto(origen) + ",d=" + punto(destino) + ",fijo=" + destinoFijo + ",lugares=" + new Gson().toJson(puntos) + ";");
        s.append("var m=L.map('m').setView(d||o||[-0.22,-78.51],11);L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'&copy; OpenStreetMap, rutas OSRM',referrerPolicy:'origin'}).addTo(m);"
            + "var po,pd;function modo(v){var r=document.querySelector(\"input[name=modo][value='\"+v+\"']\");if(r)r.checked=true;}"
            + "function pintar(){if(po)m.removeLayer(po);if(pd)m.removeLayer(pd);if(o)po=L.circleMarker(o,{radius:9,color:'#2e7d32',fillOpacity:.9}).addTo(m).bindTooltip('Partida',{permanent:true});"
            + "if(d)pd=L.circleMarker(d,{radius:9,color:'#c62828',fillOpacity:.9}).addTo(m).bindTooltip('Destino',{permanent:true});}"
            + "function elegir(p){var r=document.querySelector('input[name=modo]:checked');if(fijo||r.value=='o'){o=p;if(!d)modo('d');}else d=p;pintar();"
            + "if(o&&d)avisar('alElegirRuta','https://ruta.local/',o.concat(d).map(function(v){return v.toFixed(6)}).join(','));}"
            + "m.on('click',function(e){elegir([e.latlng.lat,e.latlng.lng])});lugares.forEach(function(l){L.circleMarker(l.p,{radius:6,color:l.a?'#1565c0':'#6a1b9a',fillOpacity:.8}).addTo(m).bindTooltip(l.n)"
            + ".on('click',function(e){L.DomEvent.stopPropagation(e);elegir(l.p)})});if(o&&!d)modo('d');pintar();var t=[];");
        String[] colores = {"#1565c0", "#ef6c00", "#6a1b9a"};
        if (rutas != null) for (Ruta r : rutas) {
            StringBuilder pts = new StringBuilder();
            for (int k = 0; k + 1 < r.trazado.size(); k += 2) pts.append(k > 0 ? "," : "").append("[" + r.trazado.get(k) + "," + r.trazado.get(k + 1) + "]");
            s.append("t.push(L.polyline([" + pts + "],{color:'" + colores[(r.numero - 1) % 3] + "',weight:" + (r.numero == 1 ? 6 : 3) + "}).addTo(m));");
        }
        s.append("if(t.length)m.fitBounds(t[0].getBounds());</script>");
        return s.toString();
    }
    private static String punto(Lugar l) { return l == null ? "null" : "[" + l.latitud + "," + l.longitud + "]"; }
}
