using TicketPremium.Comun;

Host.Publicar<WSFederacion, IFederacion>(args, 5401, "Federacion.svc", "Federacion de Futbol - SOAP");

/// <summary>La Federacion es la duena de partidos, localidades, asientos y disponibilidad.</summary>
public class WSFederacion : IFederacion
{
    public List<Partido> ListarPartidosDisponibles()
    {
        using var db = new Db("DB_FIFA");
        return db.Lista("SELECT Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo FROM PartidosFutbol WHERE FechaHora >= @p0",
            r => new Partido { Codigo = r.GetString(0), Local = r.GetString(1), Visitante = r.GetString(2), FechaHora = r.GetDateTime(3), EstadioCodigo = r.GetString(4) }, Entorno.Hoy).OrderBy(p => p.FechaHora).ThenBy(p => p.Codigo).ToList();
    }

    public List<Localidad> ListarLocalidades(string codigoPartido)
    {
        using var db = new Db("DB_FIFA");
        return db.Lista(@"SELECT l.Codigo, l.Descripcion, l.PrecioBase,
            (SELECT COUNT(*) FROM Asientos a WHERE a.LocalidadPartidoCodigo = l.Codigo AND a.Estado = 'LIBRE')
            FROM LocalidadesPartido l WHERE l.PartidoCodigo = @p0 OPTION (LOOP JOIN)",
            r => new Localidad { Codigo = r.GetString(0), Descripcion = r.GetString(1), Precio = r.GetDecimal(2), Disponibles = r.GetInt32(3) }, codigoPartido).OrderBy(l => l.Codigo).ToList();
    }

    public List<Asiento> ListarAsientos(string codigoPartido)
    {
        using var db = new Db("DB_FIFA");
        return db.Lista(@"SELECT a.CodigoAsiento, l.Codigo, a.Fila, a.Numero, a.Estado, l.PrecioBase, l.Descripcion
            FROM Asientos a JOIN LocalidadesPartido l ON l.Codigo = a.LocalidadPartidoCodigo WHERE l.PartidoCodigo = @p0 OPTION (LOOP JOIN)",
            r => new Asiento { Codigo = r.GetString(0), LocalidadCodigo = r.GetString(1), Fila = r.GetString(2), Numero = r.GetInt32(3), Estado = r.GetString(4), Precio = r.GetDecimal(5), Localidad = r.GetString(6) }, codigoPartido);
    }

    public Resultado DecrementarDisponibilidad(string codigoLocalidad, List<string> asientos)
    {
        if (asientos == null || asientos.Count == 0) return new Resultado { Mensaje = "No hay asientos." };
        using var db = new Db("DB_FIFA");
        db.Iniciar();
        foreach (var a in asientos)
            if (db.Ejecutar(@"UPDATE a SET Estado = 'VENDIDO' FROM Asientos a JOIN LocalidadesPartido l ON l.Codigo = a.LocalidadPartidoCodigo
                    JOIN PartidosFutbol p ON p.Codigo = l.PartidoCodigo
                    WHERE a.CodigoAsiento = @p0 AND l.Codigo = @p1 AND a.Estado = 'LIBRE' AND p.FechaHora >= @p2 OPTION (LOOP JOIN)", a, codigoLocalidad, Entorno.Hoy) != 1)
                return new Resultado { Mensaje = $"El asiento {a} ya no esta disponible." };
        db.Confirmar();
        return new Resultado { Ok = true, Mensaje = "Disponibilidad actualizada." };
    }

    public Resultado LiberarAsientos(List<string> asientos)
    {
        using var db = new Db("DB_FIFA");
        foreach (var a in asientos) db.Ejecutar("UPDATE Asientos SET Estado = 'LIBRE' WHERE CodigoAsiento = @p0", a);
        return new Resultado { Ok = true };
    }
}
