using System.Collections.Concurrent;
using System.ServiceModel;
namespace TicketPremium.Comun;

/// <summary>Cliente SOAP sin proxies generados y configuracion compartida.</summary>
public static class Soap
{
    static readonly ConcurrentDictionary<string, object> fabricas = new();

    public static R Llamar<T, R>(string url, Func<T, R> operacion)
    {
        var fabrica = (ChannelFactory<T>)fabricas.GetOrAdd(typeof(T).Name + url, _ => new ChannelFactory<T>(
            new BasicHttpBinding { MaxReceivedMessageSize = 20_000_000, SendTimeout = TimeSpan.FromSeconds(90) }, new EndpointAddress(url)));
        T canal = fabrica.CreateChannel();
        try { R r = operacion(canal); ((IClientChannel)canal).Close(); return r; }
        catch { ((IClientChannel)canal).Abort(); throw; }
    }

    /// <summary>Acepta una IP, "host:puerto" o la URL completa.</summary>
    public static string Url(string texto, int puerto = 5400, string servicio = "TicketPremium.svc")
    {
        texto = string.IsNullOrWhiteSpace(texto) ? "localhost" : texto.Trim();
        if (!texto.Contains("://")) texto = "http://" + texto;
        var u = new Uri(texto);
        if (u.AbsolutePath.EndsWith(".svc")) return u.ToString();
        int p = texto.Split('/')[2].Contains(':') ? u.Port : puerto;
        return $"{u.Scheme}://{u.Host}:{p}/{servicio}";
    }
}

public static class Entorno
{
    /// <summary>Variable de entorno o linea NOMBRE=valor de "03. BDD/.env" (se busca subiendo carpetas).</summary>
    public static string Valor(string nombre, string porDefecto = null)
    {
        string v = Environment.GetEnvironmentVariable(nombre);
        if (!string.IsNullOrEmpty(v)) return v;
        foreach (var inicio in new[] { Directory.GetCurrentDirectory(), AppContext.BaseDirectory })
            for (var d = new DirectoryInfo(inicio); d != null; d = d.Parent)
            {
                string f = Path.Combine(d.FullName, "03. BDD", ".env");
                if (!File.Exists(f)) continue;
                foreach (var l in File.ReadAllLines(f))
                    if (l.StartsWith(nombre + "=")) return l[(nombre.Length + 1)..].Trim().Trim('"');
            }
        return porDefecto ?? throw new InvalidOperationException($"Falta {nombre} en 03. BDD/.env");
    }
    /// <summary>Fecha simulada: inicio de la tercera fecha del Mundial.</summary>
    public static DateTime Hoy => DateTime.Parse(Valor("FECHA_SISTEMA", "2030-06-24"), System.Globalization.CultureInfo.InvariantCulture);
}
