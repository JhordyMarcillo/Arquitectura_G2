package ec.edu.monster.servidor;

import ec.edu.monster.comun.Modelos.*;
import jakarta.ws.rs.*;
import java.util.List;

/** La Federacion es la duena de partidos, localidades, asientos y disponibilidad. */
@Path("/") @Produces("application/json") @Consumes("application/json")
public class Federacion {
    @GET @Path("partidos")
    public List<Partido> partidos() {
        try (Bd db = new Bd("fifa_db")) {
            return db.lista("SELECT Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo FROM PartidosFutbol WHERE FechaHora >= ? ORDER BY FechaHora, Codigo", r -> {
                Partido p = new Partido();
                p.codigo = r.getString(1); p.local = r.getString(2); p.visitante = r.getString(3); p.fechaHora = Bd.iso(r.getString(4)); p.estadioCodigo = r.getString(5);
                return p;
            }, Config.hoy().toString());
        }
    }
    @GET @Path("partidos/{id}/localidades")
    public List<Localidad> localidades(@PathParam("id") String id) {
        try (Bd db = new Bd("fifa_db")) {
            return db.lista("SELECT l.Codigo, l.Descripcion, l.PrecioBase, (SELECT COUNT(*) FROM Asientos a WHERE a.LocalidadPartidoCodigo = l.Codigo AND a.Estado = 'LIBRE') FROM LocalidadesPartido l WHERE l.PartidoCodigo = ? ORDER BY l.Codigo", r -> {
                Localidad l = new Localidad();
                l.codigo = r.getString(1); l.descripcion = r.getString(2); l.precio = r.getBigDecimal(3); l.disponibles = r.getInt(4);
                return l;
            }, id);
        }
    }
    @GET @Path("partidos/{id}/asientos")
    public List<Asiento> asientos(@PathParam("id") String id) {
        try (Bd db = new Bd("fifa_db")) {
            return db.lista("SELECT a.CodigoAsiento, l.Codigo, a.Fila, a.Numero, a.Estado, l.PrecioBase, l.Descripcion FROM Asientos a JOIN LocalidadesPartido l ON l.Codigo = a.LocalidadPartidoCodigo WHERE l.PartidoCodigo = ?", r -> {
                Asiento a = new Asiento();
                a.codigo = r.getString(1); a.localidadCodigo = r.getString(2); a.fila = r.getString(3); a.numero = r.getInt(4);
                a.estado = r.getString(5); a.precio = r.getBigDecimal(6); a.localidad = r.getString(7);
                return a;
            }, id);
        }
    }
    @POST @Path("asientos/reservar")
    public Resultado reservar(Reserva x) {
        if (x.asientos == null || x.asientos.isEmpty()) return new Resultado(false, "No hay asientos.");
        try (Bd db = new Bd("fifa_db")) {
            db.iniciar();
            for (String a : x.asientos)
                if (db.ejecutar("UPDATE Asientos a JOIN LocalidadesPartido l ON l.Codigo = a.LocalidadPartidoCodigo JOIN PartidosFutbol p ON p.Codigo = l.PartidoCodigo SET a.Estado = 'VENDIDO' WHERE a.CodigoAsiento = ? AND l.Codigo = ? AND a.Estado = 'LIBRE' AND p.FechaHora >= ?",
                        a, x.localidad, Config.hoy().toString()) != 1)
                    return new Resultado(false, "El asiento " + a + " ya no esta disponible.");
            db.confirmar();
            return new Resultado(true, "Disponibilidad actualizada.");
        }
    }
    @POST @Path("asientos/liberar")
    public Resultado liberar(List<String> asientos) {
        try (Bd db = new Bd("fifa_db")) {
            for (String a : asientos) db.ejecutar("UPDATE Asientos SET Estado = 'LIBRE' WHERE CodigoAsiento = ?", a);
            return new Resultado(true, "");
        }
    }
}
