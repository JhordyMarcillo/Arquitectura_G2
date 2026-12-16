using TicketPremium.Comun;

public partial class WSTicketPremium : ITicketPremium
{
    static string UrlFed => Entorno.Valor("URL_FEDERACION", "http://localhost:5401/Federacion.svc");
    static string UrlBanco => Entorno.Valor("URL_BANCO", "http://localhost:5402/Banco.svc");
    static R Fed<R>(Func<IFederacion, R> f) => Soap.Llamar(UrlFed, f);
    static R Banco<R>(Func<IBanco, R> f) => Soap.Llamar(UrlBanco, f);
    static Db Base() => new("DB_TICKET");

    public Sesion Ingresar(string email, string clave)
    {
        using var db = Base();
        var c = db.Lista("SELECT Cedula, Nombre, Apellido, Rol, PasswordHash FROM Clientes WHERE Email = @p0",
            r => (Cedula: r.GetString(0), Nombre: r.GetString(1) + " " + r.GetString(2), Rol: r.GetString(3), Hash: r.GetString(4)), (email ?? "").Trim()).FirstOrDefault();
        if (c.Cedula == null || string.IsNullOrEmpty(c.Hash) || !BCrypt.Net.BCrypt.Verify(clave ?? "", c.Hash))
            return new Sesion { Mensaje = "Usuario o clave incorrectos." };
        var s = new Sesion { Ok = true, Cedula = c.Cedula, Nombre = c.Nombre, Rol = c.Rol };
        Sesiones.Crear(s);
        return s;
    }

    /// <summary>Partidos segun la Federacion; si difieren en el catalogo local, manda ella.</summary>
    List<Partido> Sincronizados(Db db)
    {
        var lista = Fed(f => f.ListarPartidosDisponibles());
        var estadios = db.Lista("SELECT Codigo, Nombre, Ciudad, ISNULL(Latitud,0), ISNULL(Longitud,0) FROM Estadios",
            r => (Cod: r.GetString(0), Nombre: r.GetString(1), Ciudad: r.IsDBNull(2) ? "" : r.GetString(2), Lat: (double)r.GetDecimal(3), Lon: (double)r.GetDecimal(4))).ToDictionary(e => e.Cod);
        var locales = db.Lista("SELECT Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo FROM Partidos",
            r => (Cod: r.GetString(0), L: r.GetString(1), V: r.GetString(2), F: r.GetDateTime(3), E: r.GetString(4))).ToDictionary(p => p.Cod);
        foreach (var p in lista)
        {
            if (!estadios.TryGetValue(p.EstadioCodigo, out var e)) continue;
            p.Estadio = e.Nombre; p.Ciudad = e.Ciudad; p.Latitud = e.Lat; p.Longitud = e.Lon;
            if (!locales.TryGetValue(p.Codigo, out var l))
                db.Ejecutar("INSERT INTO Partidos (Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo) VALUES (@p0,@p1,@p2,@p3,@p4)", p.Codigo, p.Local, p.Visitante, p.FechaHora, p.EstadioCodigo);
            else if (l.L != p.Local || l.V != p.Visitante || l.F != p.FechaHora || l.E != p.EstadioCodigo)
                db.Ejecutar("UPDATE Partidos SET EquipoLocal=@p1, EquipoVisitante=@p2, FechaHora=@p3, EstadioCodigo=@p4 WHERE Codigo=@p0", p.Codigo, p.Local, p.Visitante, p.FechaHora, p.EstadioCodigo);
        }
        return lista;
    }

    public List<Partido> Partidos(string token) { Sesiones.Exigir(token); using var db = Base(); return Sincronizados(db); }
    public List<Localidad> Localidades(string token, string partido) { Sesiones.Exigir(token); return Fed(f => f.ListarLocalidades(partido)); }

    public List<Asiento> Asientos(string token, string partido)
    {
        var s = Sesiones.Exigir(token);
        var asientos = Fed(f => f.ListarAsientos(partido));
        using var db = Base();
        var ventas = db.Lista(@"SELECT d.AsientoCodigo, ISNULL(o.Nombre + ' ' + o.Apellido, ''), c.Nombre + ' ' + c.Apellido, f.Numero, f.ClienteCedula
            FROM DetallesFactura d JOIN Facturas f ON f.Numero = d.FacturaNumero JOIN Clientes c ON c.Cedula = f.ClienteCedula
            JOIN Asientos a ON a.Codigo = d.AsientoCodigo LEFT JOIN Ocupantes o ON o.DetalleFacturaId = d.Id WHERE a.PartidoCodigo = @p0 OPTION (LOOP JOIN)",
            r => (A: r.GetString(0), Ocu: r.GetString(1), Com: r.GetString(2), Fac: r.GetString(3), Ced: r.GetString(4)), partido);
        var porCodigo = asientos.ToDictionary(a => a.Codigo);
        foreach (var v in ventas)
            if ((s.Rol == "ADMIN" || v.Ced == s.Cedula) && porCodigo.TryGetValue(v.A, out var a)) { a.Ocupante = v.Ocu; a.Comprador = v.Com; a.Factura = v.Fac; }
        return asientos;
    }

    static (decimal pct, bool credito) Forma(Db db, string forma)
    {
        var f = db.Lista("SELECT DescuentoPct FROM FormasPago WHERE Codigo = @p0", r => (decimal?)r.GetDecimal(0), forma).FirstOrDefault()
            ?? throw new CoreWCF.FaultException("Forma de pago no valida.");
        return (f, forma == "CREDITO");
    }

    /// <summary>Precios segun la Federacion; devuelve cada item con su asiento.</summary>
    static List<(ItemCompra item, Asiento asiento)> Resolver(List<ItemCompra> items)
    {
        if (items == null || items.Count == 0) throw new CoreWCF.FaultException("El carrito esta vacio.");
        if (items.Select(i => i.AsientoCodigo).Distinct().Count() != items.Count) throw new CoreWCF.FaultException("Hay asientos repetidos.");
        var r = new List<(ItemCompra, Asiento)>();
        foreach (var g in items.GroupBy(i => i.PartidoCodigo))
        {
            var mapa = Fed(f => f.ListarAsientos(g.Key)).ToDictionary(a => a.Codigo);
            foreach (var i in g)
                r.Add((i, mapa.TryGetValue(i.AsientoCodigo, out var a) && a.Estado == "LIBRE" ? a
                    : throw new CoreWCF.FaultException($"El asiento {i.AsientoCodigo} no esta disponible.")));
        }
        return r;
    }

    public Totales Cotizar(string token, List<ItemCompra> items, string formaPago)
    {
        Sesiones.Exigir(token);
        using var db = Base();
        return Reglas.Calcular(Resolver(items).Sum(x => x.asiento.Precio), Forma(db, formaPago).pct);
    }

    public ResultadoCompra Comprar(string token, List<ItemCompra> items, string formaPago, int plazoMeses)
    {
        var s = Sesiones.Exigir(token);
        if (items != null && items.Any(i => string.IsNullOrWhiteSpace(i.Nombre) || string.IsNullOrWhiteSpace(i.Apellido)))
            return new ResultadoCompra { Mensaje = "Escriba nombre y apellido de quien ocupa cada asiento." };
        using var db = Base();
        var partidos = Sincronizados(db).Select(p => p.Codigo).ToHashSet();
        if (items != null && items.Any(i => !partidos.Contains(i.PartidoCodigo))) return new ResultadoCompra { Mensaje = "Uno de los partidos ya no esta disponible." };
        var (pct, credito) = Forma(db, formaPago);
        var detalle = Resolver(items);
        var totales = Reglas.Calcular(detalle.Sum(x => x.asiento.Precio), pct);

        var tomados = new List<string>();
        int codigoCredito = 0;
        ResultadoCompra Deshacer(string motivo)
        {
            if (tomados.Count > 0) Fed(f => f.LiberarAsientos(tomados));
            if (codigoCredito > 0) Banco(b => b.AnularCredito(codigoCredito));
            return new ResultadoCompra { Mensaje = motivo };
        }
        string numero = "FAC-" + DateTime.Now.ToString("yyyyMMddHHmmssfff");
        string qr = credito ? null : Guid.NewGuid().ToString("N");
        try
        {
            foreach (var g in detalle.GroupBy(x => x.asiento.LocalidadCodigo))
            {
                var codigos = g.Select(x => x.asiento.Codigo).ToList();
                var r = Fed(f => f.DecrementarDisponibilidad(g.Key, codigos));
                if (!r.Ok) return Deshacer(r.Mensaje);
                tomados.AddRange(codigos);
            }
            if (credito)
            {
                var r = Banco(b => b.CrearCredito(s.Cedula, totales.Total, plazoMeses));
                if (!r.Ok) return Deshacer("Credito rechazado: " + r.Mensaje);
                codigoCredito = r.CreditoCodigo;
            }
            db.Iniciar();
            db.Ejecutar("INSERT INTO Facturas (Numero, Fecha, Subtotal, Descuento, Iva, Total, MetodoPago, ClienteCedula, Estado, CreditoCodigo, CodigoQr) VALUES (@p0,@p1,@p2,@p3,@p4,@p5,@p6,@p7,@p8,@p9,@p10)",
                numero, Entorno.Hoy.Add(DateTime.Now.TimeOfDay), totales.Subtotal, totales.Descuento, totales.Iva, totales.Total, formaPago, s.Cedula,
                credito ? "PAGADA" : "PENDIENTE", credito ? codigoCredito : null, qr);
            foreach (var (i, a) in detalle)
            {
                int id = (int)db.Valor("INSERT INTO DetallesFactura (FacturaNumero, AsientoCodigo, PrecioUnitario) OUTPUT INSERTED.Id VALUES (@p0,@p1,@p2)", numero, a.Codigo, a.Precio);
                db.Ejecutar("INSERT INTO Ocupantes VALUES (@p0,@p1,@p2,@p3)", id, i.Documento ?? "", i.Nombre.Trim(), i.Apellido.Trim());
                db.Ejecutar("UPDATE Asientos SET Estado = 'OCUPADO' WHERE Codigo = @p0", a.Codigo);
            }
            db.Confirmar();
        }
        catch (Exception e) { return Deshacer("No se pudo completar la compra: " + e.Message); }
        return new ResultadoCompra { Ok = true, Mensaje = "Compra registrada " + numero, CodigoQr = qr, Factura = Facturas(s.Cedula, numero).First() };
    }

    static List<Factura> Facturas(string cedula, string numero = null)
    {
        using var db = Base();
        var lista = db.Lista(@"SELECT f.Numero, f.Fecha, c.Nombre + ' ' + c.Apellido, f.MetodoPago, f.Estado, ISNULL(f.CreditoCodigo,0), f.Subtotal, f.Descuento, f.Iva, f.Total
            FROM Facturas f JOIN Clientes c ON c.Cedula = f.ClienteCedula WHERE f.ClienteCedula = @p0 AND (@p1 IS NULL OR f.Numero = @p1) OPTION (LOOP JOIN)",
            r => new Factura { Numero = r.GetString(0), Fecha = r.GetDateTime(1), Cliente = r.GetString(2), FormaPago = r.GetString(3), Estado = r.GetString(4), CreditoCodigo = r.GetInt32(5),
                Totales = new Totales { Subtotal = r.GetDecimal(6), Descuento = r.GetDecimal(7), Iva = r.GetDecimal(8), Total = r.GetDecimal(9) } }, cedula, numero).OrderByDescending(f => f.Numero).ToList();
        foreach (var f in lista)
            f.Lineas = db.Lista(@"SELECT p.EquipoLocal + ' vs ' + p.EquipoVisitante, p.Codigo, l.Descripcion, a.Fila + CAST(a.Numero AS NVARCHAR), ISNULL(o.Nombre + ' ' + o.Apellido, ''), d.PrecioUnitario
                FROM DetallesFactura d JOIN Asientos a ON a.Codigo = d.AsientoCodigo JOIN Partidos p ON p.Codigo = a.PartidoCodigo
                JOIN Localidades l ON l.Codigo = a.LocalidadCodigo LEFT JOIN Ocupantes o ON o.DetalleFacturaId = d.Id WHERE d.FacturaNumero = @p0 OPTION (LOOP JOIN)",
                r => new LineaFactura { Partido = r.GetString(0), PartidoCodigo = r.GetString(1), Localidad = r.GetString(2), Asiento = r.GetString(3), Ocupante = r.GetString(4), Precio = r.GetDecimal(5) }, f.Numero).OrderBy(l => l.PartidoCodigo).ThenBy(l => l.Localidad).ThenBy(l => l.Asiento.Length).ThenBy(l => l.Asiento).ToList();
        return lista;
    }

    public List<Factura> MisCompras(string token) => Facturas(Sesiones.Exigir(token).Cedula);

    public byte[] Qr(string token, string factura)
    {
        var s = Sesiones.Exigir(token);
        using var db = Base();
        var texto = Enlace(db, s.Cedula, factura);
        if (texto == null) return [];
        using var g = new QRCoder.QRCodeGenerator();
        using var datos = g.CreateQrCode(texto, QRCoder.QRCodeGenerator.ECCLevel.M);
        return new QRCoder.PngByteQRCode(datos).GetGraphic(6);
    }

    public string EnlacePago(string token, string factura)
    {
        var s = Sesiones.Exigir(token);
        using var db = Base();
        return Enlace(db, s.Cedula, factura);
    }

    static string Enlace(Db db, string cedula, string factura)
    {
        var codigo = (string)db.Valor("SELECT CodigoQr FROM Facturas WHERE Numero = @p0 AND ClienteCedula = @p1", factura, cedula);
        return codigo == null ? null : $"{Entorno.Valor("URL_WEB", "http://" + IpLocal() + ":5410")}/Home/Caja?factura={factura}&codigo={codigo}";
    }

    /// <summary>IP de esta PC en la red (no envia paquetes), para que un celular pueda abrir la caja.</summary>
    static string IpLocal()
    {
        try
        {
            using var u = new System.Net.Sockets.UdpClient();
            u.Connect("8.8.8.8", 53);
            return ((System.Net.IPEndPoint)u.Client.LocalEndPoint).Address.ToString();
        }
        catch (System.Net.Sockets.SocketException) { return "localhost"; }
    }

    public Factura FacturaPorQr(string factura, string codigoQr)
    {
        using var db = Base();
        var cedula = (string)db.Valor("SELECT ClienteCedula FROM Facturas WHERE Numero = @p0 AND CodigoQr = @p1", factura, (codigoQr ?? "").Trim());
        return cedula == null ? null : Facturas(cedula, factura).First();
    }

    public Resultado ConfirmarPago(string factura, string codigoQr)
    {
        using var db = Base();
        bool ok = db.Ejecutar("UPDATE Facturas SET Estado = 'PAGADA' WHERE Numero = @p0 AND CodigoQr = @p1 AND Estado = 'PENDIENTE'", factura, (codigoQr ?? "").Trim()) == 1;
        return new Resultado { Ok = ok, Mensaje = ok ? "Pago confirmado." : "No hay un pago pendiente para ese codigo." };
    }

    public List<Cuota> Amortizacion(string token, int creditoCodigo)
    {
        var s = Sesiones.Exigir(token);
        using var db = Base();
        if (s.Rol != "ADMIN" && (int)db.Valor("SELECT COUNT(*) FROM Facturas WHERE CreditoCodigo = @p0 AND ClienteCedula = @p1", creditoCodigo, s.Cedula) == 0) return [];
        return Banco(b => b.ConsultarAmortizacion(creditoCodigo));
    }

    public List<ResumenVenta> ResumenVentas(string token, string partido)
    {
        Sesiones.Exigir(token, admin: true);
        using var db = Base();
        // sin GROUP BY ni ORDER BY: se agrupa en C# (la instancia micro no tiene memoria para ordenar)
        return db.Lista(@"SELECT l.Descripcion, d.PrecioUnitario FROM DetallesFactura d JOIN Asientos a ON a.Codigo = d.AsientoCodigo
            JOIN Localidades l ON l.Codigo = a.LocalidadCodigo WHERE a.PartidoCodigo = @p0 OPTION (LOOP JOIN)",
            r => (Loc: r.GetString(0), Precio: r.GetDecimal(1)), partido)
            .GroupBy(x => x.Loc).OrderBy(g => g.Key).Select(g => new ResumenVenta { Localidad = g.Key, Vendidos = g.Count(), Total = g.Sum(x => x.Precio) }).ToList();
    }
}
