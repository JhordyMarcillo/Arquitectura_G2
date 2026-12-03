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
                ComboAgencia.ItemsSource = agencias;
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
            if (ComboAgencia.SelectedItem is DatosAgencia a)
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
            BotonRutas.IsEnabled = false;
            TextoEstado.Text = "Calculando rutas con OSRM...";
            try
            {
                rutas = (await App.Servicio.ObtenerRutasAsync(a.Codigo, latitud.Value, longitud.Value)).Rutas;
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

        private void LimpiarRutas()
        {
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
function limpiarRutas(){capas.forEach(c=>mapa.removeLayer(c));capas=[];}
function dibujarRutas(rutas){limpiarRutas();capas=rutas.map((r,i)=>L.polyline(r.trazado,{color:COLORES[i%4],weight:5,opacity:.45}).addTo(mapa));}
function seleccionarRuta(i){capas.forEach((c,j)=>{c.setStyle({weight:j===i?8:5,opacity:j===i?.95:.35});if(j===i)c.bringToFront();});if(capas[i])mapa.fitBounds(capas[i].getBounds(),{padding:[40,40]});}
mapa.on('click',e=>{fijarOrigen(e.latlng.lat,e.latlng.lng);limpiarRutas();enviar({tipo:'origen',lat:e.latlng.lat,lon:e.latlng.lng});});
</script></body></html>
""";
    }
}
