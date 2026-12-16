namespace TicketPremium.Comun;

public class Lugar
{
    public string Nombre { get; set; }
    public double Latitud { get; set; }
    public double Longitud { get; set; }
    public bool EsAgencia { get; set; }
    public override string ToString() => Nombre;
}

/// <summary>Puntos conocidos para el mapa de rutas: agencias EurekaBank (mashup anterior) y estadios.</summary>
public static class Lugares
{
    static Lugar A(string nombre, double lat, double lon) => new() { Nombre = "EurekaBank " + nombre, Latitud = lat, Longitud = lon, EsAgencia = true };

    public static readonly IReadOnlyList<Lugar> Agencias =
    [
        A("Centro", -0.220164, -78.512327), A("Norte", -0.151820, -78.484120), A("Valle", -0.292, -78.459),
        A("Sur", -0.295, -78.556), A("Cumbayá", -0.2, -78.431), A("Sangolquí", -0.331, -78.447)
    ];

    public static Lugar Estadio(Partido p) => new() { Nombre = p.Estadio, Latitud = p.Latitud, Longitud = p.Longitud };

    public static List<Lugar> Todos(IEnumerable<Partido> partidos) => [.. Agencias, .. partidos.DistinctBy(p => p.EstadioCodigo).Select(Estadio)];
}
