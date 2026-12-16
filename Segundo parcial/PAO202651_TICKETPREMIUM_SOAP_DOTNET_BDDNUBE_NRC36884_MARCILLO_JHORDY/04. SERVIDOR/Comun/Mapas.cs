using System.Globalization;
using System.Net;
using System.Text;
namespace TicketPremium.Comun;

/// <summary>Mashups graficos en HTML, comunes a web, escritorio y movil.</summary>
public static class Mapas
{
    static string N(double v) => v.ToString(CultureInfo.InvariantCulture);

    /// <summary>Estadio en SVG. Un clic en un asiento libre lo selecciona y avisa al contenedor.</summary>
    public static string Estadio(List<Asiento> asientos, IEnumerable<string> seleccionados)
    {
        var sel = new HashSet<string>(seleccionados ?? []);
        var s = new StringBuilder("<svg xmlns='http://www.w3.org/2000/svg' viewBox='35 0 600 412' style='width:100%;max-width:860px;display:block;margin:auto;background:#10203f;border-radius:12px;font-family:sans-serif;cursor:pointer'>");
        foreach (var (x, y, w, h) in new[] { (166, 2, 308, 108), (166, 309, 308, 102), (38, 100, 118, 58), (38, 232, 118, 58), (483, 100, 146, 205) })
            s.Append($"<rect x='{x}' y='{y}' width='{w}' height='{h}' rx='9' fill='#1b3263' stroke='#34508c'/>");
        s.Append("<rect x='170' y='115' width='300' height='190' rx='6' fill='#2e7d32'/>");
        for (int f = 0; f < 6; f += 2) s.Append($"<rect x='{170 + f * 50}' y='115' width='50' height='190' fill='#327f36'/>");
        s.Append("<g fill='none' stroke='#e8f5e9' stroke-width='1.5'><rect x='178' y='123' width='284' height='174'/><line x1='320' y1='123' x2='320' y2='297'/><circle cx='320' cy='210' r='32'/>"
            + "<rect x='178' y='165' width='42' height='90'/><rect x='420' y='165' width='42' height='90'/><rect x='178' y='188' width='16' height='44'/><rect x='446' y='188' width='16' height='44'/></g>");
        // localidad -> (x, y, ancho de celda, alto, columnas, titulo)
        var zonas = new Dictionary<char, (int x, int y, int w, int h, int col, string t)>
        {
            ['4'] = (173, 18, 21, 17, 14, "General Norte"), ['5'] = (173, 322, 21, 17, 14, "General Sur"),
            ['1'] = (45, 118, 21, 17, 5, "Palco Norte"), ['2'] = (45, 250, 21, 17, 5, "Palco Sur"), ['3'] = (490, 118, 27, 13, 5, "Tribuna Lateral")
        };
        foreach (var z in zonas.Values) s.Append($"<text x='{z.x}' y='{z.y - 5}' font-size='11' font-weight='bold' fill='#e6c15a'>{z.t}</text>");
        foreach (var g in asientos.GroupBy(a => a.LocalidadCodigo))
        {
            var z = zonas[g.Key[^1]];
            int i = 0;
            foreach (var a in g.OrderBy(a => a.Fila).ThenBy(a => a.Numero))
            {
                int x = z.x + (i % z.col) * z.w, y = z.y + (i / z.col) * z.h; i++;
                bool libre = a.Estado == "LIBRE";
                string color = !libre ? "#6b7280" : sel.Contains(a.Codigo) ? "#f9a825" : "#43a047";
                string info = $"{a.Localidad} {a.Fila}{a.Numero} ${a.Precio:0.00}" + (libre ? " - libre" :
                    a.Factura == null ? " - comprado" : $" - ocupa: {a.Ocupante} | compro: {a.Comprador} | {a.Factura}");
                s.Append($"<rect x='{x}' y='{y}' width='{z.w - 3}' height='{z.h - 3}' rx='2' fill='{color}' data-c='{a.Codigo}' data-l='{(libre ? 1 : 0)}' data-i='{WebUtility.HtmlEncode(info)}'><title>{WebUtility.HtmlEncode(info)}</title></rect>");
                s.Append($"<text x='{N(x + (z.w - 3) / 2.0)}' y='{N(y + (z.h - 3) / 2.0 + 2.3)}' font-size='6.5' font-weight='bold' text-anchor='middle' fill='#fff' pointer-events='none'>{a.Fila}{a.Numero}</text>");
            }
        }
        s.Append("</svg><div id='info' style='font:13px sans-serif;min-height:36px;padding:8px;text-align:center;background:#10203f;color:#e8edf7;border-radius:0 0 10px 10px'>"
            + "<span style='color:#43a047'>■</span> Disponible &nbsp; <span style='color:#6b7280'>■</span> Ocupado &nbsp; <span style='color:#f9a825'>■</span> Seleccionado</div>");
        // Quien ocupa cada asiento, a la vista (sin pasar el raton)
        var ocupados = asientos.Where(a => a.Estado != "LIBRE").OrderBy(a => a.LocalidadCodigo).ThenBy(a => a.Fila).ThenBy(a => a.Numero).ToList();
        if (ocupados.Count > 0)
        {
            s.Append("<div style='font:13px sans-serif;background:#10203f;color:#e8edf7;padding:10px;border-radius:10px;margin-top:6px'><b style='color:#e6c15a'>Quién ocupa cada asiento</b><div style='display:flex;flex-wrap:wrap;gap:6px;margin-top:6px'>");
            foreach (var a in ocupados)
                s.Append($"<span style='background:#1b3263;border:1px solid #34508c;border-radius:8px;padding:4px 9px'><b style='color:#e6c15a'>{a.Fila}{a.Numero}</b> {WebUtility.HtmlEncode(string.IsNullOrWhiteSpace(a.Ocupante) ? "comprado" : a.Ocupante)} <span style='color:#8fa0c2'>· {WebUtility.HtmlEncode(a.Localidad)}</span></span>");
            s.Append("</div></div>");
        }
        s.Append("""
<script>
document.querySelector('svg').addEventListener('click',function(e){
 var r=e.target; if(!r.dataset||!r.dataset.c)return;
 document.getElementById('info').textContent=r.dataset.i;
 if(r.dataset.l!='1')return;
 r.setAttribute('fill',r.getAttribute('fill')=='#f9a825'?'#43a047':'#f9a825');
 var c=r.dataset.c;
 if(window.chrome&&window.chrome.webview)window.chrome.webview.postMessage(c);
 else if(window.alSeleccionar)window.alSeleccionar(c);
 else location.href='https://asiento.local/'+c;
});
</script>
""");
        return s.ToString();
    }

    public static string Pagina(string cuerpo) =>
        "<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'></head><body style='margin:0;background:#10203f'>" + cuerpo + "</body></html>";

    /// <summary>
    /// Mapa de rutas (Leaflet + OSRM) donde los puntos se eligen con un clic. Cuando hay partida y destino
    /// avisa "lat1,lon1,lat2,lon2" al contenedor, que pide las rutas y vuelve a dibujar.
    /// </summary>
    public static string Navegador(List<Lugar> lugares, Lugar origen, Lugar destino, List<Ruta> rutas, bool destinoFijo)
    {
        string Punto(Lugar l) => l == null ? "null" : $"[{N(l.Latitud)},{N(l.Longitud)}]";
        var s = new StringBuilder("<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'><script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>"
            + "<div style='font:14px sans-serif;color:#111;background:#fff;padding:4px'>");
        s.Append(destinoFijo ? "Haga clic en el mapa para elegir su <b>punto de partida</b>."
            : "Clic en el mapa o en un marcador para elegir: <label><input type='radio' name='modo' value='o' checked> Partida</label> <label><input type='radio' name='modo' value='d'> Destino</label>");
        s.Append("</div><div id='m' style='height:380px'></div><script>");
        s.Append($"var o={Punto(origen)},d={Punto(destino)},fijo={(destinoFijo ? "true" : "false")};");
        s.Append("var lugares=" + System.Text.Json.JsonSerializer.Serialize(lugares.Select(l => new { n = l.Nombre, p = new[] { l.Latitud, l.Longitud }, a = l.EsAgencia })) + ";");
        s.Append("""
var m=L.map('m').setView(d||o||[-0.22,-78.51],11);
L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'&copy; OpenStreetMap, rutas OSRM',referrerPolicy:'origin'}).addTo(m);
var po,pd;
function modo(v){var r=document.querySelector("input[name=modo][value='"+v+"']");if(r)r.checked=true;}
function pintar(){
 if(po)m.removeLayer(po); if(pd)m.removeLayer(pd);
 if(o)po=L.circleMarker(o,{radius:9,color:'#2e7d32',fillOpacity:.9}).addTo(m).bindTooltip('Partida',{permanent:true});
 if(d)pd=L.circleMarker(d,{radius:9,color:'#c62828',fillOpacity:.9}).addTo(m).bindTooltip('Destino',{permanent:true});
}
function elegir(p){
 var r=document.querySelector('input[name=modo]:checked');
 if(fijo||r.value=='o'){o=p;if(!d)modo('d');}else d=p;
 pintar();
 if(o&&d){var s=o.concat(d).map(function(v){return v.toFixed(6)}).join(',');
  if(window.chrome&&window.chrome.webview)window.chrome.webview.postMessage(s);
  else if(window.alElegirRuta)window.alElegirRuta(s);
  else location.href='https://ruta.local/'+s;}
}
m.on('click',function(e){elegir([e.latlng.lat,e.latlng.lng])});
lugares.forEach(function(l){L.circleMarker(l.p,{radius:6,color:l.a?'#1565c0':'#6a1b9a',fillOpacity:.8}).addTo(m).bindTooltip(l.n)
 .on('click',function(e){L.DomEvent.stopPropagation(e);elegir(l.p)})});
if(o&&!d)modo('d');
pintar();
var t=[];
""");
        string[] colores = ["#1565c0", "#ef6c00", "#6a1b9a"];
        foreach (var r in rutas ?? [])
        {
            var pts = string.Join(",", r.Trazado.Chunk(2).Select(c => $"[{N(c[0])},{N(c[1])}]"));
            s.Append($"t.push(L.polyline([{pts}],{{color:'{colores[(r.Numero - 1) % 3]}',weight:{(r.Numero == 1 ? 6 : 3)}}}).addTo(m));");
        }
        s.Append("if(t.length)m.fitBounds(t[0].getBounds());</script>");
        return s.ToString();
    }
}
