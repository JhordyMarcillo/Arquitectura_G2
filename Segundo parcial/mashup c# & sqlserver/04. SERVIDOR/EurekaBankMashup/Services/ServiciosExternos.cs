using System.Collections.Concurrent;
using System.Globalization;
using System.Text.Json;
using EurekaBank.Models;

namespace EurekaBank.Services
{
    /// <summary>Tasas de la API REST Frankfurter, guardadas 30 minutos; si la API falla usa la ultima.</summary>
    public class ClienteFrankfurter
    {
        public static readonly string[] MONEDAS = { "USD", "EUR", "PEN", "GBP", "JPY", "CAD", "MXN", "COP", "BRL", "CHF", "CNY" };
        private static readonly HttpClient HTTP = new() { Timeout = TimeSpan.FromSeconds(8) };
        private static readonly ConcurrentDictionary<string, (DateTime Momento, RespuestaTasa Tasa)> CACHE = new();

        public async Task<RespuestaTasa> ObtenerTasaAsync(string de, string a)
        {
            if (!MONEDAS.Contains(de) || !MONEDAS.Contains(a))
            {
                throw new ExcepcionNegocio("Moneda no soportada");
            }
            if (de == a)
            {
                return new RespuestaTasa { De = de, A = a, Tasa = 1m, Fecha = DateTime.Today.ToString("yyyy-MM-dd") };
            }
            bool hay = CACHE.TryGetValue(de + a, out var guardada);
            if (hay && DateTime.UtcNow - guardada.Momento < TimeSpan.FromMinutes(30))
            {
                return guardada.Tasa;
            }
            try
            {
                using JsonDocument json = JsonDocument.Parse(await HTTP.GetStringAsync($"https://api.frankfurter.dev/v2/rate/{de}/{a}"));
                RespuestaTasa tasa = new()
                {
                    De = de,
                    A = a,
                    Tasa = json.RootElement.GetProperty("rate").GetDecimal(),
                    Fecha = json.RootElement.GetProperty("date").GetString() ?? ""
                };
                CACHE[de + a] = (DateTime.UtcNow, tasa);
                return tasa;
            }
            catch (Exception) when (hay)
            {
                return guardada.Tasa;
            }
            catch (Exception)
            {
                throw new ExcepcionNegocio("El servicio de tasas de cambio (Frankfurter) no esta disponible");
            }
        }
    }

    public record Comparacion(Agencia Agencia, double DistanciaMetros, double DuracionSegundos);

    /// <summary>Compara todas las agencias por tiempo de viaje con una sola consulta al servicio "table" de OSRM.</summary>
    public class ComparadorAgencias
    {
        private static readonly HttpClient HTTP = Crear();

        private static HttpClient Crear()
        {
            HttpClient cliente = new() { Timeout = TimeSpan.FromSeconds(15) };
            cliente.DefaultRequestHeaders.UserAgent.ParseAdd("EurekaBankMvc/1.0 (proyecto academico)");
            return cliente;
        }

        public async Task<List<Comparacion>> CompararAsync(double latitud, double longitud, List<Agencia> agencias)
        {
            static string Punto(double lat, double lon) => FormattableString.Invariant($"{lon:0.######},{lat:0.######}");
            string puntos = string.Join(';', agencias.Select(a => Punto(a.Latitud, a.Longitud)).Prepend(Punto(latitud, longitud)));
            try
            {
                using JsonDocument json = JsonDocument.Parse(await HTTP.GetStringAsync(
                        $"https://router.project-osrm.org/table/v1/driving/{puntos}?sources=0&annotations=duration,distance"));
                JsonElement tiempos = json.RootElement.GetProperty("durations")[0];
                JsonElement distancias = json.RootElement.GetProperty("distances")[0];
                return agencias.Select((a, i) => (a, t: tiempos[i + 1], d: distancias[i + 1]))
                        .Where(x => x.t.ValueKind == JsonValueKind.Number)
                        .Select(x => new Comparacion(x.a, x.d.GetDouble(), x.t.GetDouble()))
                        .OrderBy(x => x.DuracionSegundos)
                        .ToList();
            }
            catch (Exception)
            {
                throw new ExcepcionNegocio("El servicio de rutas (OSRM) no esta disponible");
            }
        }
    }
}
