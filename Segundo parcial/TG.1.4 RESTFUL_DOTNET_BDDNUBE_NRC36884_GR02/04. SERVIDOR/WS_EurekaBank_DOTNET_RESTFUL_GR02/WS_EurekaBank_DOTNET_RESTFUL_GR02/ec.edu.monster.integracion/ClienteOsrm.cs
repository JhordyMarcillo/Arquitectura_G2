using ec.edu.monster.modelos.utilidades;
using System.Globalization;
using System.Text.Json;

namespace ec.edu.monster.integracion
{
    /// <summary>
    /// Rutas por carretera con OSRM. Si el servidor no devuelve alternativas, pide variantes que
    /// pasan por un punto desviado a cada lado del trayecto directo, y marca la mas rapida y la mas corta.
    /// </summary>
    public class ClienteOsrm
    {
        private const string URL = "https://router.project-osrm.org/route/v1/driving/";
        private const int MAX_PUNTOS = 400;
        private static readonly HttpClient HTTP = new() { Timeout = TimeSpan.FromSeconds(15) };

        static ClienteOsrm()
        {
            // El servidor publico de OSRM rechaza las peticiones sin identificacion del cliente
            HTTP.DefaultRequestHeaders.UserAgent.ParseAdd("EurekaBankRest/1.0 (proyecto academico)");
        }

        public List<DatosRuta> ObtenerRutas(double latOrigen, double lonOrigen, double latDestino, double lonDestino)
        {
            try
            {
                List<DatosRuta> rutas = Consultar(new[] { (lonOrigen, latOrigen), (lonDestino, latDestino) }, true);
                if (rutas.Count < 2)
                {
                    foreach ((double lon, double lat) desvio in PuntosDesvio(latOrigen, lonOrigen, latDestino, lonDestino))
                    {
                        try
                        {
                            rutas.AddRange(Consultar(new[] { (lonOrigen, latOrigen), desvio, (lonDestino, latDestino) }, false));
                        }
                        catch (Exception)
                        {
                            // una variante que falla no impide mostrar las demas
                        }
                    }
                }

                rutas = SinDuplicados(rutas).Take(4).ToList();
                if (rutas.Count == 0)
                {
                    throw new ExcepcionNegocio(CodigosRespuesta.SERVICIO_EXTERNO, "OSRM no encontro una ruta para ese trayecto",
                            StatusCodes.Status404NotFound);
                }

                DatosRuta rapida = rutas.MinBy(r => r.DuracionSegundos)!;
                DatosRuta corta = rutas.MinBy(r => r.DistanciaMetros)!;
                for (int i = 0; i < rutas.Count; i++)
                {
                    rutas[i].Numero = i + 1;
                }
                rapida.MasRapida = true;
                corta.MasCorta = true;
                return rutas;
            }
            catch (ExcepcionNegocio)
            {
                throw;
            }
            catch (Exception e)
            {
                Console.Error.WriteLine("OSRM: " + e);
                throw new ExcepcionNegocio(CodigosRespuesta.SERVICIO_EXTERNO,
                        "El servicio de rutas (OSRM) no esta disponible en este momento",
                        StatusCodes.Status503ServiceUnavailable);
            }
        }

        private static List<DatosRuta> Consultar((double Lon, double Lat)[] puntos, bool alternativas)
        {
            string coordenadas = string.Join(';', puntos.Select(p =>
                    p.Lon.ToString("0.#######", CultureInfo.InvariantCulture) + "," + p.Lat.ToString("0.#######", CultureInfo.InvariantCulture)));
            string url = URL + coordenadas + "?alternatives=" + (alternativas ? "true" : "false")
                    + "&overview=full&geometries=geojson&steps=true";

            string json = HTTP.GetStringAsync(url).GetAwaiter().GetResult();
            using JsonDocument documento = JsonDocument.Parse(json);
            JsonElement raiz = documento.RootElement;
            if (raiz.GetProperty("code").GetString() != "Ok")
            {
                return new List<DatosRuta>();
            }

            List<DatosRuta> rutas = new();
            foreach (JsonElement ruta in raiz.GetProperty("routes").EnumerateArray())
            {
                DatosRuta datos = new()
                {
                    DistanciaMetros = Math.Round(ruta.GetProperty("distance").GetDouble(), 1),
                    DuracionSegundos = Math.Round(ruta.GetProperty("duration").GetDouble(), 1),
                    Trazado = Simplificar(ruta.GetProperty("geometry").GetProperty("coordinates"))
                };
                foreach (JsonElement tramo in ruta.GetProperty("legs").EnumerateArray())
                {
                    foreach (JsonElement paso in tramo.GetProperty("steps").EnumerateArray())
                    {
                        datos.Indicaciones.Add(Describir(paso));
                    }
                }
                rutas.Add(datos);
            }
            return rutas;
        }

        private static List<double[]> Simplificar(JsonElement coordenadas)
        {
            int total = coordenadas.GetArrayLength();
            int salto = Math.Max(1, (int)Math.Ceiling(total / (double)MAX_PUNTOS));
            List<double[]> trazado = new();
            int indice = 0;
            foreach (JsonElement punto in coordenadas.EnumerateArray())
            {
                if (indice % salto == 0 || indice == total - 1)
                {
                    trazado.Add(new[] { Math.Round(punto[1].GetDouble(), 6), Math.Round(punto[0].GetDouble(), 6) });
                }
                indice++;
            }
            return trazado;
        }

        private static (double Lon, double Lat)[] PuntosDesvio(double latO, double lonO, double latD, double lonD)
        {
            double mediaLat = (latO + latD) / 2, mediaLon = (lonO + lonD) / 2;
            double dLat = latD - latO, dLon = lonD - lonO;
            double largo = Math.Sqrt(dLat * dLat + dLon * dLon);
            if (largo == 0)
            {
                largo = 1;
            }
            double k = Math.Max(0.006, largo * 0.25); // desvio proporcional al trayecto (minimo ~650 m)
            return new[] { 1, -1 }.Select(lado => (mediaLon + lado * (-dLat / largo) * k, mediaLat + lado * (dLon / largo) * k)).ToArray();
        }

        private static List<DatosRuta> SinDuplicados(List<DatosRuta> rutas)
        {
            List<DatosRuta> unicas = new();
            foreach (DatosRuta ruta in rutas)
            {
                if (!unicas.Any(u => Math.Abs(u.DistanciaMetros - ruta.DistanciaMetros) < 50
                        && Math.Abs(u.DuracionSegundos - ruta.DuracionSegundos) < 30))
                {
                    unicas.Add(ruta);
                }
            }
            return unicas;
        }

        private static string Describir(JsonElement paso)
        {
            JsonElement maniobra = paso.GetProperty("maneuver");
            string tipo = maniobra.GetProperty("type").GetString() ?? string.Empty;
            string giro = maniobra.TryGetProperty("modifier", out JsonElement m) ? TraducirGiro(m.GetString()) : string.Empty;
            string nombre = paso.TryGetProperty("name", out JsonElement n) ? n.GetString() ?? string.Empty : string.Empty;
            string via = nombre.Length > 0 ? " por " + nombre : string.Empty;

            string texto = tipo switch
            {
                "depart" => "Salga" + via,
                "arrive" => "Llego a la agencia",
                "turn" or "end of road" => "Gire " + giro + via,
                "roundabout" or "rotary" => "En la redondel tome la salida " + (maniobra.TryGetProperty("exit", out JsonElement e) ? e.GetInt32() : 1) + via,
                "merge" => "Incorporese" + via,
                "fork" => "En la bifurcacion siga " + giro + via,
                _ => "Continue" + (giro.Length > 0 ? " " + giro : string.Empty) + via
            };

            double distancia = paso.GetProperty("distance").GetDouble();
            if (distancia > 0)
            {
                texto += distancia >= 1000
                        ? " (" + (distancia / 1000).ToString("0.0", CultureInfo.InvariantCulture) + " km)"
                        : " (" + Math.Round(distancia) + " m)";
            }
            return texto;
        }

        private static string TraducirGiro(string? modificador) => modificador switch
        {
            "left" => "a la izquierda",
            "right" => "a la derecha",
            "straight" => "recto",
            "slight left" => "ligeramente a la izquierda",
            "slight right" => "ligeramente a la derecha",
            "sharp left" => "cerrado a la izquierda",
            "sharp right" => "cerrado a la derecha",
            "uturn" => "en U",
            _ => string.Empty
        };
    }
}
