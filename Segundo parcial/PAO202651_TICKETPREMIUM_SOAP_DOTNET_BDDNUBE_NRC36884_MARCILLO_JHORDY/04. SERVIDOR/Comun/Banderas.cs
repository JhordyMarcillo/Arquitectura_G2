namespace TicketPremium.Comun;

/// <summary>Bandera de cada seleccion (flagcdn.com). Los cruces por definir usan la bandera neutra de la ONU.</summary>
public static class Banderas
{
    static readonly Dictionary<string, string> codigos = new() { ["Alemania"] = "de", ["Arabia Saudita"] = "sa", ["Argelia"] = "dz", ["Argentina"] = "ar", ["Australia"] = "au", ["Austria"] = "at", ["Bélgica"] = "be", ["Bosnia y Herzegovina"] = "ba", ["Brasil"] = "br", ["Cabo Verde"] = "cv", ["Canadá"] = "ca", ["Chequia"] = "cz", ["Colombia"] = "co", ["Corea del Sur"] = "kr", ["Costa de Marfil"] = "ci", ["Croacia"] = "hr", ["Curazao"] = "cw", ["Ecuador"] = "ec", ["EE. UU."] = "us", ["Egipto"] = "eg", ["Escocia"] = "gb-sct", ["España"] = "es", ["Francia"] = "fr", ["Ghana"] = "gh", ["Haití"] = "ht", ["Inglaterra"] = "gb-eng", ["Irak"] = "iq", ["Irán"] = "ir", ["Japón"] = "jp", ["Jordania"] = "jo", ["Marruecos"] = "ma", ["México"] = "mx", ["Noruega"] = "no", ["Nueva Zelanda"] = "nz", ["Países Bajos"] = "nl", ["Panamá"] = "pa", ["Paraguay"] = "py", ["Portugal"] = "pt", ["Qatar"] = "qa", ["RD Congo"] = "cd", ["Senegal"] = "sn", ["Sudáfrica"] = "za", ["Suecia"] = "se", ["Suiza"] = "ch", ["Túnez"] = "tn", ["Türkiye"] = "tr", ["Uruguay"] = "uy", ["Uzbekistán"] = "uz" };
    public static string Url(string equipo) => $"https://flagcdn.com/w80/{codigos.GetValueOrDefault(equipo ?? "", "un")}.png";
}
