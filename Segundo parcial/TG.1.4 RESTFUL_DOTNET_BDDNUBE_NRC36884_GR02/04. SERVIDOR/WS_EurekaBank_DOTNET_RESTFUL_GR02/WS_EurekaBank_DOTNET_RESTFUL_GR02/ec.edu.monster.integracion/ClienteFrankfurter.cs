using ec.edu.monster.modelos.utilidades;
using System.Collections.Concurrent;
using System.Globalization;
using System.Text.Json;

namespace ec.edu.monster.integracion
{
    /// <summary>
    /// Tasas de cambio de la API REST Frankfurter. Guarda cada tasa 30 minutos; si la API falla
    /// usa la ultima tasa guardada, y si no hay ninguna responde con un error claro (EXT-001).
    /// </summary>
    public class ClienteFrankfurter
    {
        public static readonly string[] MONEDAS = { "PEN", "USD", "EUR", "GBP", "JPY", "CAD", "MXN", "COP", "BRL", "CHF", "CNY" };

        private const string URL = "https://api.frankfurter.dev/v2/rate/{0}/{1}";
        private static readonly TimeSpan VIGENCIA = TimeSpan.FromMinutes(30);
        private static readonly HttpClient HTTP = new() { Timeout = TimeSpan.FromSeconds(8) };
        private static readonly ConcurrentDictionary<string, (DateTime Momento, RespuestaTasa Tasa)> CACHE = new();

        public virtual RespuestaTasa ObtenerTasa(string de, string a)
        {
            string origen = Validar(de), destino = Validar(a);
            if (origen == destino)
            {
                return new RespuestaTasa { De = origen, A = destino, Tasa = 1m, Fecha = DateTime.Today.ToString("yyyy-MM-dd") };
            }

            string clave = origen + "/" + destino;
            if (CACHE.TryGetValue(clave, out var guardada) && DateTime.UtcNow - guardada.Momento < VIGENCIA)
            {
                return guardada.Tasa;
            }

            try
            {
                string json = HTTP.GetStringAsync(string.Format(URL, origen, destino)).GetAwaiter().GetResult();
                using JsonDocument documento = JsonDocument.Parse(json);
                JsonElement raiz = documento.RootElement;
                RespuestaTasa tasa = new()
                {
                    De = origen,
                    A = destino,
                    Tasa = raiz.GetProperty("rate").GetDecimal(),
                    Fecha = raiz.GetProperty("date").GetString() ?? string.Empty
                };
                CACHE[clave] = (DateTime.UtcNow, tasa);
                return tasa;
            }
            catch (Exception) when (guardada.Tasa is not null)
            {
                return guardada.Tasa;
            }
            catch (Exception)
            {
                throw new ExcepcionNegocio(CodigosRespuesta.SERVICIO_EXTERNO,
                        "El servicio de tasas de cambio (Frankfurter) no esta disponible en este momento",
                        StatusCodes.Status503ServiceUnavailable);
            }
        }

        public static string Validar(string? moneda)
        {
            string codigo = (moneda ?? string.Empty).Trim().ToUpper(CultureInfo.InvariantCulture);
            if (Array.IndexOf(MONEDAS, codigo) < 0)
            {
                throw new ExcepcionNegocio(CodigosRespuesta.DATOS_INCONSISTENTES,
                        "Moneda no soportada: '" + codigo + "'. Use una de: " + string.Join(", ", MONEDAS));
            }
            return codigo;
        }
    }
}
