using ec.edu.monster.modelos;
using Microsoft.Web.WebView2.Core;
using System.IO;
using System.Text.Json;
using System.Windows;
using System.Windows.Controls;

namespace ec.edu.monster.vistas
{
    /// <summary>
    /// Mapa de agencias: Leaflet + OpenStreetMap dentro de WebView2. Las agencias (SQL Server) y las rutas (OSRM)
    /// las entrega el servidor REST; el mapa solo las dibuja. Un clic en el mapa fija el punto de partida.
    /// </summary>
    public partial class PaginaAgencias : UserControl
    {
        private static readonly JsonSerializerOptions JSON = new(JsonSerializerDefaults.Web);
        private static readonly (string Nombre, double Lat, double Lon)[] PUNTOS =
        {
            ("Plaza Grande (centro de Quito)", -0.2201, -78.5123),
            ("Parque La Carolina", -0.1807, -78.4840),
            ("Terminal Quitumbe", -0.2950, -78.5560),
            ("Valle de Los Chillos", -0.3100, -78.4500)
        };

        private readonly VentanaPrincipal ventana;
        private List<DatosAgencia> agencias = new();
        private List<DatosRuta> rutas = new();
        private double? latitud, longitud;
        private bool mapaListo;
        private bool enRecorrido;
        private double? latDestino, lonDestino;
        private const string PUNTO = "PUNTO";

        public PaginaAgencias(VentanaPrincipal ventana)
        {
            InitializeComponent();
            this.ventana = ventana;
            ComboOrigen.ItemsSource = PUNTOS.Select(p => p.Nombre).Append("Un punto del mapa (haga clic en el mapa)").ToList();
            ComboOrigen.SelectionChanged += ComboOrigen_SelectionChanged;
            ComboOrigen.SelectedIndex = 0;
            Loaded += async (_, _) => await IniciarAsync();
        }

        private async Task IniciarAsync()
        {
            try
            {
                string carpeta = Path.Combine(Path.GetTempPath(), "EurekaBankWebView2");
                CoreWebView2Environment entorno = await CoreWebView2Environment.CreateAsync(null, carpeta);
                await Mapa.EnsureCoreWebView2Async(entorno);
                Mapa.CoreWebView2.WebMessageReceived += Mapa_Mensaje;
                // OpenStreetMap rechaza (403) las teselas sin Referer; NavigateToString carga la pagina sin origen.
                Mapa.CoreWebView2.AddWebResourceRequestedFilter("https://*.tile.openstreetmap.org/*", CoreWebView2WebResourceContext.Image);
                Mapa.CoreWebView2.WebResourceRequested += (_, a) =>
                {
                    a.Request.Headers.SetHeader("Referer", "https://eurekabank.gr02.local/");
                    a.Request.Headers.SetHeader("User-Agent", "EurekaBankEscritorio/1.0 (proyecto academico ESPE)");
                };
                Mapa.CoreWebView2.NavigationCompleted += async (_, _) =>
                {
                    mapaListo = true;
                    await CargarAgenciasAsync();
                };
                Mapa.NavigateToString(HTML_MAPA);
            }
            catch (Exception e)
            {
                ventana.Notificar("No se pudo iniciar el mapa (WebView2): " + e.Message, esError: true);
            }
        }

        private async Task CargarAgenciasAsync()
        {
            try
            {
                agencias = (await App.Servicio.ListarAgenciasAsync()).Agencias;
                ComboAgencia.ItemsSource = agencias.Append(new DatosAgencia { Codigo = PUNTO, Nombre = "Otro destino (clic en el mapa)" }).ToList();
                await Mapa.ExecuteScriptAsync("cargarAgencias(" + JsonSerializer.Serialize(agencias, JSON) + ")");
                if (PUNTOS.Length > 0)
                {
                    await FijarOrigenAsync(PUNTOS[0].Lat, PUNTOS[0].Lon, PUNTOS[0].Nombre);
                }
            }
            catch (ExcepcionServicio e)
            {
                ventana.ManejarError(e);
            }
        }

        private void Mapa_Mensaje(object? sender, CoreWebView2WebMessageReceivedEventArgs e)
        {
            using JsonDocument doc = JsonDocument.Parse(e.WebMessageAsJson);
            JsonElement raiz = doc.RootElement;
            string tipo = raiz.GetProperty("tipo").GetString() ?? string.Empty;
            if (tipo == "origen")
            {
                latitud = raiz.GetProperty("lat").GetDouble();
                longitud = raiz.GetProperty("lon").GetDouble();
                ComboOrigen.SelectionChanged -= ComboOrigen_SelectionChanged;
                ComboOrigen.SelectedIndex = PUNTOS.Length;
                ComboOrigen.SelectionChanged += ComboOrigen_SelectionChanged;
                TextoOrigen.Text = $"Punto del mapa: {latitud:0.0000}, {longitud:0.0000}";
                LimpiarRutas();
            }
            else if (tipo == "destino")
            {
                latDestino = raiz.GetProperty("lat").GetDouble();
                lonDestino = raiz.GetProperty("lon").GetDouble();
                TextoAgencia.Text = $"Punto de llegada: {latDestino:0.0000}, {lonDestino:0.0000}";
                LimpiarRutas();
            }
            else if (tipo == "posicion")
            {
                _ = AvanzarAsync(raiz.GetProperty("lat").GetDouble(), raiz.GetProperty("lon").GetDouble());
            }
            else if (tipo == "agencia")
            {
                string codigo = raiz.GetProperty("codigo").GetString() ?? string.Empty;
                ComboAgencia.SelectedItem = agencias.FirstOrDefault(a => a.Codigo == codigo);
            }
        }

        private async void ComboOrigen_SelectionChanged(object sender, SelectionChangedEventArgs e)
        {
            int i = ComboOrigen.SelectedIndex;
            if (i >= 0 && i < PUNTOS.Length && mapaListo)
            {
                await FijarOrigenAsync(PUNTOS[i].Lat, PUNTOS[i].Lon, PUNTOS[i].Nombre);
            }
        }

        private async Task FijarOrigenAsync(double lat, double lon, string nombre)
        {
            latitud = lat;
            longitud = lon;
            TextoOrigen.Text = nombre;
            LimpiarRutas();
            await Mapa.ExecuteScriptAsync($"fijarOrigen({lat.ToString(System.Globalization.CultureInfo.InvariantCulture)},{lon.ToString(System.Globalization.CultureInfo.InvariantCulture)})");
        }

        private async void ComboAgencia_SelectionChanged(object sender, SelectionChangedEventArgs e)
        {
            LimpiarRutas();
            bool libre = (ComboAgencia.SelectedItem as DatosAgencia)?.Codigo == PUNTO;
            if (mapaListo) await Mapa.ExecuteScriptAsync(libre ? "setModo('llegada')" : "setModo('partida')");
            if (libre)
            {
                TextoAgencia.Text = "Haga clic en el mapa para marcar el punto de llegada.";
            }
            else if (ComboAgencia.SelectedItem is DatosAgencia a)
            {
                TextoAgencia.Text = $"{a.Direccion}, {a.Ciudad}\nTel. {a.Telefono} · {a.Correo}\nHorario: {a.Horario}\nServicios: {a.Servicios}";
                if (mapaListo)
                {
                    await Mapa.ExecuteScriptAsync($"resaltarAgencia('{a.Codigo}')");
                }
            }
        }

        private async void CalcularRutas_Click(object sender, RoutedEventArgs e)
        {
            if (latitud is null || longitud is null) { ventana.Notificar("Indique el punto de partida.", esError: true); return; }
            if (ComboAgencia.SelectedItem is not DatosAgencia a) { ventana.Notificar("Seleccione una agencia.", esError: true); return; }
            string codigo = a.Codigo;
            if (codigo == PUNTO)
            {
                if (latDestino is null || lonDestino is null) { ventana.Notificar("Marque el punto de llegada en el mapa.", esError: true); return; }
                codigo = FormattableString.Invariant($"PUNTO:{latDestino.Value:0.000000},{lonDestino.Value:0.000000}");
            }
            BotonRutas.IsEnabled = false;
            TextoEstado.Text = "Calculando rutas con OSRM...";
            try
            {
                rutas = (await App.Servicio.ObtenerRutasAsync(codigo, latitud.Value, longitud.Value)).Rutas;
                ListaRutas.ItemsSource = rutas.Select(r => $"Ruta {r.Numero} · {r.DistanciaTexto} · {r.DuracionTexto}"
                        + (r.MasRapida ? "  [MAS RAPIDA]" : "") + (r.MasCorta ? "  [MAS CORTA]" : "")).ToList();
                TextoEstado.Text = rutas.Count == 1 ? "Se encontro una sola ruta." : $"{rutas.Count} rutas alternativas calculadas con OSRM.";
                await Mapa.ExecuteScriptAsync("dibujarRutas(" + JsonSerializer.Serialize(rutas, JSON) + ")");
                ListaRutas.SelectedIndex = IndiceMejor();
            }
            catch (ExcepcionServicio ex)
            {
                if (ex.RequiereLogin) { ventana.ManejarError(ex); return; }
                TextoEstado.Text = "No se pudieron calcular las rutas: " + ex.Message;
            }
            finally
            {
                BotonRutas.IsEnabled = true;
            }
        }

        private int IndiceMejor()
        {
            int i = rutas.FindIndex(r => RadioCorta.IsChecked == true ? r.MasCorta : r.MasRapida);
            return i < 0 ? 0 : i;
        }

        private void Criterio_Changed(object sender, RoutedEventArgs e)
        {
            if (rutas.Count > 0 && IsLoaded) ListaRutas.SelectedIndex = IndiceMejor();
        }

        private async void ListaRutas_SelectionChanged(object sender, SelectionChangedEventArgs e)
        {
            int i = ListaRutas.SelectedIndex;
            if (i < 0 || i >= rutas.Count) return;
            ListaIndicaciones.ItemsSource = rutas[i].Indicaciones.Select((t, n) => $"{n + 1}. {t}").ToList();
            await Mapa.ExecuteScriptAsync($"seleccionarRuta({i})");
        }

        private async void Recorrido_Click(object sender, RoutedEventArgs e)
        {
            if (enRecorrido) { TerminarRecorrido(); return; }
            if (rutas.Count == 0 || latitud is null || longitud is null) { ventana.Notificar("Primero calcule las rutas.", esError: true); return; }
            enRecorrido = true;
            BotonRecorrido.Content = "Detener recorrido";
            await Mapa.ExecuteScriptAsync("setModo('posicion')");
            await AvanzarAsync(latitud.Value, longitud.Value);
        }

        /// <summary>Muestra cuanto falta desde la posicion indicada (clic en el mapa durante el recorrido).</summary>
        private async Task AvanzarAsync(double lat, double lon)
        {
            if (!enRecorrido) return;
            string json = await Mapa.ExecuteScriptAsync(FormattableString.Invariant($"avance({lat},{lon})"));
            TextoAvance.Text = JsonSerializer.Deserialize<string>(json) + "  (clic en el mapa para avanzar)";
        }

        private void TerminarRecorrido()
        {
            enRecorrido = false;
            BotonRecorrido.Content = "Iniciar recorrido";
            TextoAvance.Text = string.Empty;
            if (!mapaListo) return;
            bool libre = (ComboAgencia.SelectedItem as DatosAgencia)?.Codigo == PUNTO;
            _ = Mapa.ExecuteScriptAsync(libre ? "finRecorrido();setModo('llegada')" : "finRecorrido();setModo('partida')");
        }

        private void LimpiarRutas()
        {
            TerminarRecorrido();
            rutas = new List<DatosRuta>();
            ListaRutas.ItemsSource = null;
            ListaIndicaciones.ItemsSource = null;
            TextoEstado.Text = string.Empty;
            if (mapaListo) _ = Mapa.ExecuteScriptAsync("limpiarRutas()");
        }

        private const string HTML_MAPA = """
<!doctype html><html><head><meta charset="utf-8"/>
<link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
<style>html,body,#m{height:100%;margin:0}.yo{width:16px;height:16px;border-radius:50%;background:#dc2626;border:3px solid #fff;box-shadow:0 0 0 2px #dc2626}</style>
</head><body><div id="m"></div>
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script>
const mapa=L.map('m').setView([-0.1807,-78.4678],12);
L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'&copy; OpenStreetMap · rutas OSRM'}).addTo(mapa);
const COLORES=['#1d4ed8','#059669','#dc2626','#d97706'];
let marcadores={},origen=null,capas=[];
const enviar=o=>window.chrome.webview.postMessage(o);
function cargarAgencias(lista){const lim=[];lista.forEach(a=>{const m=L.marker([a.latitud,a.longitud],{title:a.nombre}).addTo(mapa).bindPopup('<b>'+a.nombre+'</b><br>'+a.direccion+'<br>'+a.horario);m.on('click',()=>enviar({tipo:'agencia',codigo:a.codigo}));marcadores[a.codigo]=m;lim.push([a.latitud,a.longitud]);});if(lim.length)mapa.fitBounds(lim,{padding:[40,40]});}
function resaltarAgencia(c){const m=marcadores[c];if(m){m.openPopup();mapa.panTo(m.getLatLng());}}
function fijarOrigen(lat,lon){const ic=L.divIcon({className:'',html:'<div class="yo"></div>',iconSize:[16,16],iconAnchor:[8,8]});if(origen)origen.setLatLng([lat,lon]);else origen=L.marker([lat,lon],{icon:ic}).addTo(mapa).bindPopup('Punto de partida');}
function limpiarRutas(){capas.forEach(c=>mapa.removeLayer(c));capas=[];rutasJs=[];finRecorrido();}
function dibujarRutas(rutas){limpiarRutas();rutasJs=rutas;capas=rutas.map((r,i)=>L.polyline(r.trazado,{color:COLORES[i%4],weight:5,opacity:.45}).addTo(mapa));}
function seleccionarRuta(i){elegida=i;capas.forEach((c,j)=>{c.setStyle({weight:j===i?8:5,opacity:j===i?.95:.35});if(j===i)c.bringToFront();});if(capas[i])mapa.fitBounds(capas[i].getBounds(),{padding:[40,40]});}
// ---- destino libre y avance del recorrido ----
let modo='partida',rutasJs=[],elegida=0,marcaDestino=null,marcaActual=null;
function setModo(x){modo=x;}
function fijarDestino(lat,lon){if(marcaDestino)marcaDestino.setLatLng([lat,lon]);else marcaDestino=L.marker([lat,lon]).addTo(mapa).bindPopup('Destino elegido');}
function finRecorrido(){if(marcaActual){mapa.removeLayer(marcaActual);marcaActual=null;}}
const txtKm=m=>m>=1000?(m/1000).toFixed(1)+' km':Math.round(m)+' m';
function avance(lat,lon){const r=rutasJs[elegida];if(!r)return '';const pos=[lat,lon];
if(marcaActual)marcaActual.setLatLng(pos);else marcaActual=L.circleMarker(pos,{radius:8,color:'#fff',weight:3,fillColor:'#16a34a',fillOpacity:1}).addTo(mapa);
const t=r.trazado,k=Math.cos(lat*Math.PI/180);let mejor=null;
for(let i=0;i+1<t.length;i++){const a=t[i],b=t[i+1],dx=(b[1]-a[1])*k,dy=b[0]-a[0],l=dx*dx+dy*dy;
const u=l?Math.max(0,Math.min(1,((lon-a[1])*k*dx+(lat-a[0])*dy)/l)):0,p=[a[0]+u*(b[0]-a[0]),a[1]+u*(b[1]-a[1])],d=mapa.distance(pos,p);
if(!mejor||d<mejor.d)mejor={d:d,i:i,p:p};}
if(!mejor)return '';if(mapa.distance(pos,t[t.length-1])<40)return 'Ha llegado a su destino.';
let resto=mapa.distance(mejor.p,t[mejor.i+1]);for(let j=mejor.i+1;j+1<t.length;j++)resto+=mapa.distance(t[j],t[j+1]);
resto+=mejor.d;const min=r.distanciaMetros?Math.round(r.duracionSegundos*resto/r.distanciaMetros/60):0;
return 'Faltan '+txtKm(resto)+' (aprox. '+min+' min)'+(mejor.d>200?' - esta a '+txtKm(mejor.d)+' de la ruta':'');}
mapa.on('click',e=>{const lat=e.latlng.lat,lon=e.latlng.lng;if(modo==='posicion'){enviar({tipo:'posicion',lat:lat,lon:lon});return;}limpiarRutas();if(modo==='llegada'){fijarDestino(lat,lon);enviar({tipo:'destino',lat:lat,lon:lon});}else{fijarOrigen(lat,lon);enviar({tipo:'origen',lat:lat,lon:lon});}});
</script></body></html>
""";
    }
}
