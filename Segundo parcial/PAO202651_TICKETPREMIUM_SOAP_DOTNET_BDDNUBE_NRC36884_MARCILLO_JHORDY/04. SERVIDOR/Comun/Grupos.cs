namespace TicketPremium.Comun;

/// <summary>Grupos del sorteo del Mundial 2026 (la base de datos no los guarda).</summary>
public static class Grupos
{
    static readonly Dictionary<string, char> porEquipo = new[]
    {
        "México,Sudáfrica,Corea del Sur,Chequia", "Canadá,Bosnia y Herzegovina,Qatar,Suiza",
        "Brasil,Marruecos,Haití,Escocia", "EE. UU.,Paraguay,Australia,Türkiye",
        "Alemania,Curazao,Costa de Marfil,Ecuador", "Países Bajos,Japón,Suecia,Túnez",
        "Bélgica,Egipto,Irán,Nueva Zelanda", "España,Cabo Verde,Arabia Saudita,Uruguay",
        "Francia,Senegal,Irak,Noruega", "Argentina,Argelia,Austria,Jordania",
        "Portugal,RD Congo,Uzbekistán,Colombia", "Inglaterra,Croacia,Ghana,Panamá"
    }.SelectMany((equipos, i) => equipos.Split(',').Select(e => (e, letra: (char)('A' + i)))).ToDictionary(x => x.e, x => x.letra);

    public static string De(string equipo) => porEquipo.TryGetValue(equipo ?? "", out var g) ? $"Grupo {g}" : "Eliminatorias";
}
