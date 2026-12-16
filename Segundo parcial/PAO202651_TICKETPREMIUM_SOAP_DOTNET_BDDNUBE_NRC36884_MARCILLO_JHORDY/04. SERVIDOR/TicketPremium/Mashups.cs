using System.Globalization;
using System.Text.Json;
using TicketPremium.Comun;

/// <summary>Mashups: conversion de moneda (Frankfurter) y rutas (OSRM).</summary>
public partial class WSTicketPremium
{
    static readonly HttpClient http = Crear();
    static HttpClient Crear()
    {
        var h = new HttpClient { Timeout = TimeSpan.FromSeconds(20) };
        h.DefaultRequestHeaders.UserAgent.ParseAdd("TicketPremium/1.0");
        return h;
    }
    static JsonElement Json(string url) => JsonDocument.Parse(http.GetStringAsync(url).GetAwaiter().GetResult()).RootElement;

    public Conversion Convertir(decimal monto, string moneda)
    {
        moneda = (moneda ?? "").Trim().ToUpperInvariant();
        if (moneda.Length != 3 || !moneda.All(char.IsLetter)) return new Conversion { Mensaje = "Moneda no valida." };
        if (moneda == "USD") return new Conversion { Ok = true, Convertido = monto, Tasa = 1, Mensaje = $"{monto:0.00} USD" };
        try
        {
            var j = Json($"https://api.frankfurter.app/latest?from=USD&to={moneda}");
            decimal tasa = j.GetProperty("rates").GetProperty(moneda).GetDecimal(), r = Math.Round(monto * tasa, 2);
            return new Conversion { Ok = true, Tasa = tasa, Convertido = r, Fecha = j.GetProperty("date").GetString(), Mensaje = $"{monto:0.00} USD = {r:0.00} {moneda}" };
        }
        catch (Exception) { return new Conversion { Mensaje = "No se pudo consultar la tasa de cambio." }; }
    }

    public List<Ruta> Rutas(string token, string partido, double latitud, double longitud)
    {
        Sesiones.Exigir(token);
        using var db = Base();
        var fin = db.Lista("SELECT e.Latitud, e.Longitud FROM Partidos p JOIN Estadios e ON e.Codigo = p.EstadioCodigo WHERE p.Codigo = @p0 OPTION (LOOP JOIN)",
            r => ((double)r.GetDecimal(0), (double)r.GetDecimal(1)), partido).FirstOrDefault();
        return Osrm(latitud, longitud, fin.Item1, fin.Item2);
    }

    public List<Ruta> RutasPuntos(string token, double latOrigen, double lonOrigen, double latDestino, double lonDestino)
    {
        Sesiones.Exigir(token);
        return Osrm(latOrigen, lonOrigen, latDestino, lonDestino);
    }

    static List<Ruta> Osrm(double lat1, double lon1, double lat2, double lon2)
    {
        string N(double v) => v.ToString(CultureInfo.InvariantCulture);
        JsonElement j;
        try { j = Json($"https://router.project-osrm.org/route/v1/driving/{N(lon1)},{N(lat1)};{N(lon2)},{N(lat2)}?alternatives=true&overview=simplified&geometries=geojson&steps=true"); }
        catch (HttpRequestException) { return []; } // sin camino por carretera entre los puntos
        var lista = new List<Ruta>();
        foreach (var r in j.GetProperty("routes").EnumerateArray())
        {
            var ruta = new Ruta { Numero = lista.Count + 1, DistanciaKm = r.GetProperty("distance").GetDouble() / 1000, Minutos = r.GetProperty("duration").GetDouble() / 60 };
            foreach (var c in r.GetProperty("geometry").GetProperty("coordinates").EnumerateArray()) { ruta.Trazado.Add(c[1].GetDouble()); ruta.Trazado.Add(c[0].GetDouble()); }
            foreach (var paso in r.GetProperty("legs")[0].GetProperty("steps").EnumerateArray())
            {
                var m = paso.GetProperty("maneuver");
                string mod = m.TryGetProperty("modifier", out var x) ? x.GetString() : "";
                string giro = m.GetProperty("type").GetString() == "arrive" ? "Llegue al destino" : mod.Contains("left") ? "Gire a la izquierda" : mod.Contains("right") ? "Gire a la derecha" : "Siga";
                string calle = paso.GetProperty("name").GetString();
                ruta.Indicaciones.Add($"{giro}{(string.IsNullOrEmpty(calle) ? "" : " por " + calle)} ({paso.GetProperty("distance").GetDouble():0} m)");
            }
            lista.Add(ruta);
        }
        return lista;
    }
}
