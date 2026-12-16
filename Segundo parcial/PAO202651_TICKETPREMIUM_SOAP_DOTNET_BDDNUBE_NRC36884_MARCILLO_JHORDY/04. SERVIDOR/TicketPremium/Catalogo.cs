using System.Globalization;
using TicketPremium.Comun;

/// <summary>CRUD generico de las tablas del catalogo. La primera columna es la clave.</summary>
public partial class WSTicketPremium
{
    static readonly Dictionary<string, string[]> columnas = new()
    {
        ["Paises"] = ["Codigo", "Nombre", "Continente"],
        ["Estadios"] = ["Codigo", "Nombre", "Ciudad", "CapacidadTotal", "PaisCodigo", "Latitud", "Longitud"],
        ["Localidades"] = ["Codigo", "Descripcion", "Capacidad", "PrecioBase", "EstadioCodigo"],
        ["Partidos"] = ["Codigo", "EquipoLocal", "EquipoVisitante", "FechaHora", "EstadioCodigo"],
        ["Clientes"] = ["Cedula", "Nombre", "Apellido", "FechaNacimiento", "Genero", "Telefono", "Email", "Rol", "Clave"],
        ["FormasPago"] = ["Codigo", "Nombre", "DescuentoPct"],
    };
    // tablas que dependen de cada una: no se borra un registro en uso (las claves foraneas borran en cascada)
    static readonly Dictionary<string, string[]> usos = new()
    {
        ["Paises"] = ["Estadios WHERE PaisCodigo"], ["Estadios"] = ["Localidades WHERE EstadioCodigo", "Partidos WHERE EstadioCodigo"],
        ["Localidades"] = ["Asientos WHERE LocalidadCodigo"], ["Partidos"] = ["Asientos WHERE PartidoCodigo"],
        ["Clientes"] = ["Facturas WHERE ClienteCedula"], ["FormasPago"] = ["Facturas WHERE MetodoPago"],
    };
    static string[] Cols(string tabla) => columnas.TryGetValue(tabla ?? "", out var c) ? c : throw new CoreWCF.FaultException("Tabla no valida.");

    public List<string> Tablas(string token) { Sesiones.Exigir(token, true); return columnas.Keys.ToList(); }

    public Tabla ListarTabla(string token, string tabla)
    {
        Sesiones.Exigir(token, true);
        var cols = Cols(tabla);
        using var db = Base();
        var filas = db.Lista($"SELECT {string.Join(",", cols.Select(c => c == "Clave" ? "'' AS Clave" : c))} FROM {tabla}",
            r => Enumerable.Range(0, cols.Length).Select(i => r.IsDBNull(i) ? "" : r.GetValue(i) is DateTime d ? d.ToString("yyyy-MM-dd HH:mm") : Convert.ToString(r.GetValue(i), CultureInfo.InvariantCulture)).ToList());
        return new Tabla { Columnas = cols.ToList(), Filas = filas.OrderBy(f => f[0], StringComparer.OrdinalIgnoreCase).ToList() };
    }

    public Resultado Guardar(string token, string tabla, List<string> valores, bool nuevo)
    {
        Sesiones.Exigir(token, true);
        var cols = Cols(tabla);
        if (valores == null || valores.Count != cols.Length || string.IsNullOrWhiteSpace(valores[0])) return new Resultado { Mensaje = "Complete la clave y los datos." };
        var campos = cols.ToList();
        var v = valores.Select(x => string.IsNullOrWhiteSpace(x) ? null : (object)x.Trim()).ToList();
        if (tabla == "Clientes")
        {
            string clave = valores[^1];
            campos[^1] = "PasswordHash";
            if (!string.IsNullOrEmpty(clave)) v[^1] = BCrypt.Net.BCrypt.HashPassword(clave);
            else if (nuevo) return new Resultado { Mensaje = "Un cliente nuevo necesita clave." };
            else { campos.RemoveAt(campos.Count - 1); v.RemoveAt(v.Count - 1); }
        }
        using var db = Base();
        try
        {
            int n = nuevo
                ? db.Ejecutar($"INSERT INTO {tabla} ({string.Join(",", campos)}) VALUES ({string.Join(",", campos.Select((_, i) => "@p" + i))})", v.ToArray())
                : db.Ejecutar($"UPDATE {tabla} SET {string.Join(",", campos.Skip(1).Select((c, i) => $"{c}=@p{i + 1}"))} WHERE {campos[0]}=@p0", v.ToArray());
            return new Resultado { Ok = n == 1, Mensaje = n == 1 ? "Guardado." : "No se encontro el registro." };
        }
        catch (Microsoft.Data.SqlClient.SqlException e) { return new Resultado { Mensaje = "No se pudo guardar: " + e.Message.Split('\n')[0] }; }
    }

    public Resultado Eliminar(string token, string tabla, string clave)
    {
        Sesiones.Exigir(token, true);
        var cols = Cols(tabla);
        using var db = Base();
        foreach (var uso in usos[tabla])
            if ((int)db.Valor($"SELECT COUNT(*) FROM {uso} = @p0", clave) > 0)
                return new Resultado { Mensaje = "No se puede eliminar: hay registros que lo usan en " + uso.Split(' ')[0] + "." };
        bool ok = db.Ejecutar($"DELETE FROM {tabla} WHERE {cols[0]} = @p0", clave) == 1;
        return new Resultado { Ok = ok, Mensaje = ok ? "Eliminado." : "No se encontro el registro." };
    }
}
