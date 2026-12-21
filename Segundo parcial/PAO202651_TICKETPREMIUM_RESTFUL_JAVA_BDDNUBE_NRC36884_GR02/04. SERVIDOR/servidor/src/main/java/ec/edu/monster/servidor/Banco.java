package ec.edu.monster.servidor;

import ec.edu.monster.comun.Modelos.*;
import jakarta.ws.rs.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Core bancario y credito. */
@Path("/") @Produces("application/json") @Consumes("application/json")
public class Banco {
    private record Cliente(int id, String estado, String genero, LocalDate nace) { }

    private static Evaluacion evaluar(Bd db, String cedula) {
        LocalDate hoy = Config.hoy();
        Evaluacion e = new Evaluacion();
        Cliente c = db.uno("SELECT Id, Estado, Genero, FechaNacimiento FROM Clientes WHERE Cedula = ? FOR UPDATE",
            r -> new Cliente(r.getInt(1), r.getString(2), r.getString(3), LocalDate.parse(r.getString(4))), cedula);
        if (c == null) { e.mensaje = "El solicitante no es cliente del banco."; return e; }
        String movs = "FROM Movimientos m JOIN Cuentas k ON k.Numero = m.CuentaNumero WHERE k.ClienteId = ? AND m.Tipo = ? AND m.Fecha > ? AND m.Fecha <= ?";
        String motivo = Reglas.motivo("ACTIVO".equals(c.estado()), c.genero().startsWith("M"), c.nace(),
            db.contar("SELECT COUNT(*) " + movs, c.id(), "DEP", hoy.minusMonths(1).toString(), hoy.toString()) > 0,
            db.contar("SELECT COUNT(*) FROM Creditos WHERE ClienteId = ? AND Estado = 'ACTIVO'", c.id()) > 0, hoy);
        if (motivo != null) { e.mensaje = motivo; return e; }
        String promedio = "SELECT COALESCE(AVG(m.Monto), 0) " + movs, desde = hoy.minusMonths(3).toString();
        e.montoMaximo = Reglas.montoMaximo(db.uno(promedio, r -> r.getBigDecimal(1), c.id(), "DEP", desde, hoy.toString()),
            db.uno(promedio, r -> r.getBigDecimal(1), c.id(), "RET", desde, hoy.toString()));
        e.ok = e.montoMaximo.signum() > 0;
        e.mensaje = e.ok ? "Sujeto de credito." : "Sus retiros no dejan capacidad de pago.";
        return e;
    }

    @GET @Path("creditos/evaluacion/{cedula}")
    public Evaluacion evaluacion(@PathParam("cedula") String cedula) { try (Bd db = new Bd("banco_db")) { return evaluar(db, cedula); } }

    @POST @Path("creditos")
    public ResultadoCredito crear(Credito x) {
        ResultadoCredito res = new ResultadoCredito();
        if (x.plazoMeses < 3 || x.plazoMeses > 18) { res.mensaje = "El plazo debe estar entre 3 y 18 meses."; return res; }
        try (Bd db = new Bd("banco_db")) {
            db.iniciar(); // el FOR UPDATE de evaluar impide dos creditos simultaneos
            Evaluacion e = evaluar(db, x.cedula);
            if (!e.ok) { res.mensaje = e.mensaje; return res; }
            if (x.monto.signum() <= 0 || x.monto.compareTo(e.montoMaximo) > 0) { res.mensaje = "El monto " + x.monto + " supera el maximo aprobado " + e.montoMaximo + "."; return res; }
            res.cuotas = Reglas.amortizacion(x.monto, x.plazoMeses, Config.hoy());
            res.creditoCodigo = db.insertar("INSERT INTO Creditos (ClienteId, Monto, PlazoMeses, TasaAnual, FechaAprobacion, Estado) SELECT Id, ?, ?, ?, ?, 'ACTIVO' FROM Clientes WHERE Cedula = ?",
                x.monto, x.plazoMeses, Reglas.TASA_ANUAL, Config.hoy().toString(), x.cedula);
            for (Cuota q : res.cuotas)
                db.ejecutar("INSERT INTO Amortizaciones (CreditoCodigo, NumeroCuota, ValorCuota, InteresPagado, CapitalPagado, Saldo, FechaPago) VALUES (?,?,?,?,?,?,?)",
                    res.creditoCodigo, q.numero, q.valor, q.interes, q.capital, q.saldo, q.fechaPago);
            db.confirmar();
            res.ok = true; res.mensaje = "Credito aprobado.";
            return res;
        }
    }
    @GET @Path("creditos/{id}/amortizacion")
    public List<Cuota> amortizacion(@PathParam("id") int id) {
        try (Bd db = new Bd("banco_db")) {
            return db.lista("SELECT NumeroCuota, ValorCuota, InteresPagado, CapitalPagado, Saldo, FechaPago FROM Amortizaciones WHERE CreditoCodigo = ? ORDER BY NumeroCuota", r -> {
                Cuota q = new Cuota();
                q.numero = r.getInt(1); q.valor = r.getBigDecimal(2); q.interes = r.getBigDecimal(3); q.capital = r.getBigDecimal(4); q.saldo = r.getBigDecimal(5); q.fechaPago = r.getString(6);
                return q;
            }, id);
        }
    }
    @DELETE @Path("creditos/{id}")
    public Resultado anular(@PathParam("id") int id) {
        try (Bd db = new Bd("banco_db")) { return new Resultado(db.ejecutar("UPDATE Creditos SET Estado = 'ANULADO' WHERE Codigo = ?", id) == 1, ""); }
    }
}
