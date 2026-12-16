using TicketPremium.Comun;

Host.Publicar<WSBanco, IBanco>(args, 5402, "Banco.svc", "Core bancario y credito - SOAP");

public class WSBanco : IBanco
{
    static Evaluacion Evaluar(Db db, string cedula)
    {
        var hoy = Entorno.Hoy;
        var c = db.Lista("SELECT Id, Estado, Genero, FechaNacimiento FROM Clientes WHERE Cedula = @p0",
            r => (Id: r.GetGuid(0), Estado: r.GetString(1), Genero: r.GetString(2), Nace: r.GetDateTime(3)), cedula).FirstOrDefault();
        if (c.Id == Guid.Empty) return new Evaluacion { Mensaje = "El solicitante no es cliente del banco." };

        const string movs = "FROM Movimientos m JOIN Cuentas k ON k.Numero = m.CuentaNumero WHERE k.ClienteId = @p0 AND m.Tipo = @p1 AND m.Fecha > @p2 AND m.Fecha <= @p3 OPTION (LOOP JOIN)";
        decimal Promedio(string tipo) => (decimal)(db.Valor("SELECT AVG(m.Monto) " + movs, c.Id, tipo, hoy.AddMonths(-3), hoy) ?? 0m);

        string motivo = Reglas.Motivo(c.Estado == "ACTIVO", c.Genero.StartsWith('M'), c.Nace,
            (int)db.Valor("SELECT COUNT(*) " + movs, c.Id, "DEP", hoy.AddMonths(-1), hoy) > 0,
            (int)db.Valor("SELECT COUNT(*) FROM Creditos WHERE ClienteId = @p0 AND Estado = 'ACTIVO'", c.Id) > 0, hoy);
        if (motivo != null) return new Evaluacion { Mensaje = motivo };
        decimal max = Reglas.MontoMaximo(Promedio("DEP"), Promedio("RET"));
        return new Evaluacion { Ok = max > 0, MontoMaximo = max, Mensaje = max > 0 ? "Sujeto de credito." : "Sus retiros no dejan capacidad de pago." };
    }

    public Evaluacion EvaluarCredito(string cedula) { using var db = new Db("DB_BANCO"); return Evaluar(db, cedula); }

    public ResultadoCredito CrearCredito(string cedula, decimal monto, int plazoMeses)
    {
        if (plazoMeses < 3 || plazoMeses > 18) return new ResultadoCredito { Mensaje = "El plazo debe estar entre 3 y 18 meses." };
        using var db = new Db("DB_BANCO");
        db.Iniciar();
        db.Ejecutar("EXEC sp_getapplock @Resource = @p0, @LockMode = 'Exclusive'", "credito-" + cedula);
        var e = Evaluar(db, cedula);
        if (!e.Ok) return new ResultadoCredito { Mensaje = e.Mensaje };
        if (monto <= 0 || monto > e.MontoMaximo) return new ResultadoCredito { Mensaje = $"El monto {monto:0.00} supera el maximo aprobado {e.MontoMaximo:0.00}." };
        int codigo = (int)db.Valor(@"INSERT INTO Creditos (ClienteId, Monto, PlazoMeses, TasaAnual, FechaAprobacion, Estado)
            OUTPUT INSERTED.Codigo SELECT Id, @p1, @p2, @p3, @p4, 'ACTIVO' FROM Clientes WHERE Cedula = @p0", cedula, monto, plazoMeses, Reglas.TasaAnual, Entorno.Hoy);
        var cuotas = Reglas.Amortizacion(monto, plazoMeses, Entorno.Hoy);
        foreach (var q in cuotas)
            db.Ejecutar("INSERT INTO Amortizaciones (CreditoCodigo, NumeroCuota, ValorCuota, InteresPagado, CapitalPagado, Saldo, FechaPago) VALUES (@p0,@p1,@p2,@p3,@p4,@p5,@p6)",
                codigo, q.Numero, q.Valor, q.Interes, q.Capital, q.Saldo, q.FechaPago);
        db.Confirmar();
        return new ResultadoCredito { Ok = true, CreditoCodigo = codigo, Cuotas = cuotas, Mensaje = "Credito aprobado." };
    }

    public List<Cuota> ConsultarAmortizacion(int codigoCredito)
    {
        using var db = new Db("DB_BANCO");
        return db.Lista("SELECT NumeroCuota, ValorCuota, InteresPagado, CapitalPagado, Saldo, FechaPago FROM Amortizaciones WHERE CreditoCodigo = @p0",
            r => new Cuota { Numero = r.GetInt32(0), Valor = r.GetDecimal(1), Interes = r.GetDecimal(2), Capital = r.GetDecimal(3), Saldo = r.GetDecimal(4), FechaPago = r.GetDateTime(5) }, codigoCredito).OrderBy(c => c.Numero).ToList();
    }

    public Resultado AnularCredito(int codigoCredito)
    {
        using var db = new Db("DB_BANCO");
        return new Resultado { Ok = db.Ejecutar("UPDATE Creditos SET Estado = 'ANULADO' WHERE Codigo = @p0", codigoCredito) == 1 };
    }
}
