using System.Globalization;
using Microsoft.AspNetCore.Mvc;
using TicketPremium.Comun;

public class HomeController : Base
{
    [HttpGet] public IActionResult Entrar() => View();

    [HttpPost, ValidateAntiForgeryToken]
    public IActionResult Entrar(string email, string clave)
    {
        var s = S(x => x.Ingresar(email, clave));
        if (!s.Ok) { TempData["mensaje"] = s.Mensaje; return View(); }
        HttpContext.Session.Clear();
        HttpContext.Session.SetString("token", s.Token);
        HttpContext.Session.SetString("nombre", s.Nombre);
        HttpContext.Session.SetString("rol", s.Rol);
        return RedirectToAction("Index");
    }

    public IActionResult Salir() { HttpContext.Session.Clear(); return RedirectToAction("Entrar"); }
    public IActionResult Index() => View();

    public IActionResult Partidos()
    {
        ViewBag.Todos = true;
        return View(S(x => x.Partidos(Token)));
    }

    [HttpPost, ValidateAntiForgeryToken]
    public IActionResult Quitar(string asiento)
    {
        var c = Carrito;
        c.RemoveAll(i => i.AsientoCodigo == asiento);
        Carrito = c;
        return RedirectToAction("Carrito");
    }

    public IActionResult Partido(string id)
    {
        ViewBag.Partido = S(x => x.Partidos(Token)).First(p => p.Codigo == id);
        ViewBag.Localidades = S(x => x.Localidades(Token, id));
        ViewBag.Seleccion = Carrito.Where(i => i.PartidoCodigo == id).Select(i => i.AsientoCodigo).ToList();
        return View(S(x => x.Asientos(Token, id)));
    }

    [HttpPost, ValidateAntiForgeryToken]
    public IActionResult Agregar(string partido, string asientos)
    {
        var elegidos = (asientos ?? "").Split(',', StringSplitOptions.RemoveEmptyEntries);
        var carrito = Carrito;
        var previos = carrito.Where(i => i.PartidoCodigo == partido).ToDictionary(i => i.AsientoCodigo);
        carrito.RemoveAll(i => i.PartidoCodigo == partido);
        carrito.AddRange(elegidos.Select(a => previos.GetValueOrDefault(a) ?? new ItemCompra { PartidoCodigo = partido, AsientoCodigo = a, Nombre = "", Apellido = "", Documento = "" }));
        Carrito = carrito;
        TempData["mensaje"] = $"{elegidos.Length} asiento(s) de este partido en el carrito. Puede agregar otros partidos.";
        return RedirectToAction("Carrito");
    }

    [ActionName("Carrito")]
    public IActionResult VerCarrito()
    {
        var c = Carrito;
        int quitados = c.Count == 0 ? 0 : Carritos.Depurar(c, p => S(x => x.Asientos(Token, p)));
        if (quitados > 0) { Carrito = c; ViewBag.Aviso = $"Se quitaron {quitados} asiento(s) que ya estaban comprados."; }
        ViewBag.Partidos = c.Count == 0 ? null : S(x => x.Partidos(Token)).ToDictionary(p => p.Codigo);
        if (c.Count > 0)
        {
            try
            {
                ViewBag.Efectivo = S(x => x.Cotizar(Token, c, "EFECTIVO"));
                ViewBag.Credito = S(x => x.Cotizar(Token, c, "CREDITO"));
            }
            catch (System.ServiceModel.FaultException e) when (!e.Message.Contains("Sesion")) { ViewBag.Error = e.Message; }
        }
        return View("Carrito", c);
    }

    public IActionResult Vaciar() { Carrito = []; return RedirectToAction("Carrito"); }

    [HttpPost, ValidateAntiForgeryToken]
    public IActionResult Comprar(List<ItemCompra> items, string forma, int plazo)
    {
        foreach (var i in items) i.Documento ??= "";
        Carrito = items;
        var r = S(x => x.Comprar(Token, items, forma, plazo));
        TempData["mensaje"] = r.Mensaje;
        if (!r.Ok) return RedirectToAction("Carrito");
        Carrito = [];
        return RedirectToAction("Compra", new { id = r.Factura.Numero });
    }

    public IActionResult Compras()
    {
        ViewBag.Partidos = S(x => x.Partidos(Token)).ToDictionary(p => p.Codigo);
        return View(S(x => x.MisCompras(Token)));
    }

    public IActionResult Compra(string id, string moneda)
    {
        var f = S(x => x.MisCompras(Token)).First(x => x.Numero == id);
        if (f.CreditoCodigo > 0) ViewBag.Cuotas = S(x => x.Amortizacion(Token, f.CreditoCodigo));
        if (f.Estado == "PENDIENTE")
        {
            ViewBag.Qr = Convert.ToBase64String(S(x => x.Qr(Token, id)));
            ViewBag.Enlace = S(x => x.EnlacePago(Token, id));
        }
        if (moneda != null) ViewBag.Conversion = S(x => x.Convertir(f.Totales.Total, moneda)).Mensaje;
        var partidos = S(x => x.Partidos(Token)).ToDictionary(p => p.Codigo);
        var mapas = new List<(Partido, string)>();
        foreach (var g in f.Lineas.GroupBy(l => l.PartidoCodigo))
            if (partidos.TryGetValue(g.Key, out var p))
                mapas.Add((p, Mapas.Estadio(S(x => x.Asientos(Token, g.Key)), [])));
        ViewBag.Mapas = mapas;
        return View(f);
    }

    /// <summary>Consulta que hace la pantalla de la compra mientras espera el pago.</summary>
    public IActionResult Estado(string id) => Content(S(x => x.MisCompras(Token)).FirstOrDefault(f => f.Numero == id)?.Estado ?? "");

    /// <summary>Caja: se abre al escanear el QR (sin sesion; el codigo del enlace autoriza).</summary>
    public IActionResult Caja(string factura, string codigo)
    {
        ViewBag.Codigo = codigo;
        return View(S(x => x.FacturaPorQr(factura, codigo)));
    }

    [HttpPost, ValidateAntiForgeryToken]
    public IActionResult Pagar(string factura, string codigo)
    {
        TempData["mensaje"] = S(x => x.ConfirmarPago(factura, codigo)).Mensaje;
        return RedirectToAction("Caja", new { factura, codigo });
    }

    /// <summary>Sin id: ruta libre entre dos puntos; con id (partido): destino fijo en su estadio.</summary>
    public IActionResult Rutas(string id, string p)
    {
        var partidos = S(x => x.Partidos(Token));
        var partido = partidos.FirstOrDefault(x => x.Codigo == id);
        Lugar origen = null, destino = partido == null ? null : Lugares.Estadio(partido);
        List<Ruta> rutas = [];
        var v = (p ?? "").Split(',').Select(t => double.TryParse(t, NumberStyles.Float, CultureInfo.InvariantCulture, out var d) ? d : double.NaN).ToArray();
        if (v.Length == 4 && !v.Any(double.IsNaN))
        {
            origen = new Lugar { Nombre = "Partida", Latitud = v[0], Longitud = v[1] };
            destino = new Lugar { Nombre = "Destino", Latitud = v[2], Longitud = v[3] };
            rutas = S(x => x.RutasPuntos(Token, v[0], v[1], v[2], v[3]));
            ViewBag.Calculado = true;
        }
        ViewBag.Partido = partido;
        ViewBag.Mapa = Mapas.Navegador(Lugares.Todos(partidos), origen, destino, rutas, partido != null);
        return View(rutas);
    }
}
