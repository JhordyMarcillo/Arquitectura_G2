using ec.edu.monster.modelos;
using System.Globalization;
using System.Text.Json;

namespace ec.edu.monster.vistas
{
    /// <summary>
    /// Mapa de agencias: Leaflet + OpenStreetMap en un WebView. Agencias (SQL Server) y rutas (OSRM) llegan
    /// del servidor REST. El punto de partida sale del GPS del telefono o de un toque en el mapa.
    /// </summary>
    public partial class PaginaAgencias : ContentPage
    {
        private static readonly JsonSerializerOptions JSON = new(JsonSerializerDefaults.Web);
        private const double LAT_REFERENCIA = -0.2201, LON_REFERENCIA = -78.5123; // Plaza Grande

        private List<DatosAgencia> agencias = new();
        private List<DatosRuta> rutas = new();
        private double latitud = LAT_REFERENCIA, longitud = LON_REFERENCIA;
        private bool mapaListo, agenciasCargadas;

        public PaginaAgencias()
        {
            InitializeComponent();
            Mapa.Source = new HtmlWebViewSource { Html = HTML_MAPA };
        }

        protected override async void OnAppearing()
        {
            base.OnAppearing();
            await CargarAgenciasAsync();
        }

        private async Task CargarAgenciasAsync()
        {
            if (agenciasCargadas) return;
            try
            {
                agencias = (await App.Servicio.ListarAgenciasAsync()).Agencias;
                PickerAgencia.ItemsSource = agencias.Select(a => a.Nombre).ToList();
                agenciasCargadas = true;
                await EnviarAgenciasAsync();
            }
            catch (ExcepcionServicio e)
            {
                if (e.RequiereLogin) { App.VolverAlLogin(e.Message); return; }
                TextoEstado.Text = e.Message;
            }
        }

        private async Task EnviarAgenciasAsync()
        {
            if (!mapaListo || !agenciasCargadas) return;
            await Mapa.EvaluateJavaScriptAsync("cargarAgencias(" + JsonSerializer.Serialize(agencias, JSON) + ")");
            await Mapa.EvaluateJavaScriptAsync($"fijarOrigen({Num(latitud)},{Num(longitud)})");
        }

        private async void Mapa_Navigated(object? sender, WebNavigatedEventArgs e)
        {
            mapaListo = true;
            await EnviarAgenciasAsync();
        }

        /// <summary>El mapa avisa con URLs eureka://... que se interceptan aqui.</summary>
        private void Mapa_Navigating(object? sender, WebNavigatingEventArgs e)
        {
            if (!e.Url.StartsWith("eureka://", StringComparison.Ordinal)) return;
            e.Cancel = true;
            Uri uri = new(e.Url);
            Dictionary<string, string> datos = uri.Query.TrimStart('?').Split('&', StringSplitOptions.RemoveEmptyEntries)
                    .Select(p => p.Split('=')).ToDictionary(p => p[0], p => Uri.UnescapeDataString(p[1]));
            if (uri.Host == "origen")
            {
                latitud = double.Parse(datos["lat"], CultureInfo.InvariantCulture);
                longitud = double.Parse(datos["lon"], CultureInfo.InvariantCulture);
                TextoOrigen.Text = $"Punto del mapa: {latitud:0.0000}, {longitud:0.0000}";
                LimpiarRutas();
            }
            else if (uri.Host == "agencia")
            {
                int i = agencias.FindIndex(a => a.Codigo == datos["codigo"]);
                if (i >= 0) PickerAgencia.SelectedIndex = i;
            }
        }

        private async void Ubicacion_Clicked(object? sender, EventArgs e)
        {
            try
            {
                PermissionStatus permiso = await Permissions.RequestAsync<Permissions.LocationWhenInUse>();
                Location? posicion = permiso == PermissionStatus.Granted
                        ? await Geolocation.Default.GetLocationAsync(new GeolocationRequest(GeolocationAccuracy.Medium, TimeSpan.FromSeconds(10)))
                        : null;
                if (posicion is null) throw new FeatureNotEnabledException("Sin ubicacion");
                latitud = posicion.Latitude;
                longitud = posicion.Longitude;
                TextoOrigen.Text = $"Ubicacion obtenida: {latitud:0.0000}, {longitud:0.0000}";
            }
            catch (Exception)
            {
                latitud = LAT_REFERENCIA;
                longitud = LON_REFERENCIA;
                TextoOrigen.Text = "No se pudo obtener la ubicacion (permiso o GPS). Se usa la Plaza Grande; toque el mapa para cambiarla.";
            }
            LimpiarRutas();
            if (mapaListo) await Mapa.EvaluateJavaScriptAsync($"fijarOrigen({Num(latitud)},{Num(longitud)},true)");
        }

        private async void PickerAgencia_SelectedIndexChanged(object? sender, EventArgs e)
        {
            LimpiarRutas();
            int i = PickerAgencia.SelectedIndex;
            if (i < 0 || i >= agencias.Count) return;
            DatosAgencia a = agencias[i];
            TextoAgencia.Text = $"{a.Direccion}, {a.Ciudad}\nTel. {a.Telefono}\nHorario: {a.Horario}\nServicios: {a.Servicios}";
            if (mapaListo) await Mapa.EvaluateJavaScriptAsync($"resaltarAgencia('{a.Codigo}')");
        }

        private async void Rutas_Clicked(object? sender, EventArgs e)
        {
            int i = PickerAgencia.SelectedIndex;
            if (i < 0 || i >= agencias.Count) { TextoEstado.Text = "Seleccione una agencia."; return; }
            BotonRutas.IsEnabled = false;
            TextoEstado.Text = "Calculando rutas con OSRM...";
            try
            {
                rutas = (await App.Servicio.ObtenerRutasAsync(agencias[i].Codigo, latitud, longitud)).Rutas;
                TextoEstado.Text = rutas.Count == 1 ? "Se encontro una sola ruta." : $"{rutas.Count} rutas alternativas calculadas con OSRM.";
                await Mapa.EvaluateJavaScriptAsync("dibujarRutas(" + JsonSerializer.Serialize(rutas, JSON) + ")");

                ListaRutas.Children.Clear();
                for (int n = 0; n < rutas.Count; n++)
                {
                    DatosRuta r = rutas[n];
                    int indice = n;
                    Button boton = new()
                    {
                        Text = $"Ruta {r.Numero} · {r.DistanciaTexto} · {r.DuracionTexto}" + (r.MasRapida ? " · MAS RAPIDA" : "") + (r.MasCorta ? " · MAS CORTA" : ""),
                        FontSize = 12, Margin = new Thickness(0, 4), BackgroundColor = Color.FromArgb("#EFF6FF"), TextColor = Color.FromArgb("#1E3A8A"), CornerRadius = 10
                    };
                    boton.Clicked += async (_, _) => await SeleccionarAsync(indice);
                    ListaRutas.Children.Add(boton);
                }
                await SeleccionarAsync(Math.Max(0, rutas.FindIndex(r => r.MasRapida)));
            }
            catch (ExcepcionServicio ex)
            {
                if (ex.RequiereLogin) { App.VolverAlLogin(ex.Message); return; }
                TextoEstado.Text = "No se pudieron calcular las rutas: " + ex.Message;
            }
            finally
            {
                BotonRutas.IsEnabled = true;
            }
        }

        private async Task SeleccionarAsync(int i)
        {
            if (i < 0 || i >= rutas.Count) return;
            TextoIndicaciones.Text = string.Join("\n", rutas[i].Indicaciones.Select((t, n) => $"{n + 1}. {t}"));
            await Mapa.EvaluateJavaScriptAsync($"seleccionarRuta({i})");
        }

        private void LimpiarRutas()
        {
            rutas = new List<DatosRuta>();
            ListaRutas.Children.Clear();
            TextoIndicaciones.Text = string.Empty;
            if (mapaListo) _ = Mapa.EvaluateJavaScriptAsync("limpiarRutas()");
        }

        private static string Num(double v) => v.ToString(CultureInfo.InvariantCulture);

        private const string HTML_MAPA = """
<!doctype html><html><head><meta charset="utf-8"/><meta name="viewport" content="width=device-width, initial-scale=1"/>
<link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
<style>html,body,#m{height:100%;margin:0}.yo{width:16px;height:16px;border-radius:50%;background:#dc2626;border:3px solid #fff;box-shadow:0 0 0 2px #dc2626}</style>
</head><body><div id="m"></div>
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script>
const mapa=L.map('m').setView([-0.1807,-78.4678],11);
L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'&copy; OpenStreetMap · OSRM'}).addTo(mapa);
const COLORES=['#1d4ed8','#059669','#dc2626','#d97706'];
let marcadores={},origen=null,capas=[];
const avisar=u=>{window.location.href=u;};
function cargarAgencias(lista){const lim=[];lista.forEach(a=>{const m=L.marker([a.latitud,a.longitud],{title:a.nombre}).addTo(mapa).bindPopup('<b>'+a.nombre+'</b><br>'+a.direccion);m.on('click',()=>avisar('eureka://agencia?codigo='+encodeURIComponent(a.codigo)));marcadores[a.codigo]=m;lim.push([a.latitud,a.longitud]);});if(lim.length)mapa.fitBounds(lim,{padding:[30,30]});}
function resaltarAgencia(c){const m=marcadores[c];if(m){m.openPopup();mapa.panTo(m.getLatLng());}}
function fijarOrigen(lat,lon,centrar){const ic=L.divIcon({className:'',html:'<div class="yo"></div>',iconSize:[16,16],iconAnchor:[8,8]});if(origen)origen.setLatLng([lat,lon]);else origen=L.marker([lat,lon],{icon:ic}).addTo(mapa).bindPopup('Punto de partida');if(centrar)mapa.setView([lat,lon],13);}
function limpiarRutas(){capas.forEach(c=>mapa.removeLayer(c));capas=[];}
function dibujarRutas(rutas){limpiarRutas();capas=rutas.map((r,i)=>L.polyline(r.trazado,{color:COLORES[i%4],weight:5,opacity:.45}).addTo(mapa));}
function seleccionarRuta(i){capas.forEach((c,j)=>{c.setStyle({weight:j===i?8:5,opacity:j===i?.95:.35});if(j===i)c.bringToFront();});if(capas[i])mapa.fitBounds(capas[i].getBounds(),{padding:[30,30]});}
mapa.on('click',e=>{fijarOrigen(e.latlng.lat,e.latlng.lng,false);limpiarRutas();avisar('eureka://origen?lat='+e.latlng.lat+'&lon='+e.latlng.lng);});
</script></body></html>
""";
    }
}
