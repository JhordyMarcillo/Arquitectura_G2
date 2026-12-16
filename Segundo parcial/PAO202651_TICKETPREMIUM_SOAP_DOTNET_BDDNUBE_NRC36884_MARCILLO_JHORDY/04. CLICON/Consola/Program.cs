using System.Globalization;
using TicketPremium.Comun;

Console.OutputEncoding = System.Text.Encoding.UTF8;
Console.Title = "Ticket Premium Monster";
void Titulo(string t)
{
    Console.ForegroundColor = ConsoleColor.Yellow;
    Console.WriteLine($"\n╔{new string('═', 62)}╗\n║ {t,-60} ║\n╚{new string('═', 62)}╝");
    Console.ResetColor();
}
string Leer(string etiqueta) { Console.Write(etiqueta + ": "); return (Console.ReadLine() ?? Salir()).Trim(); }
string Salir() { Environment.Exit(0); return ""; }
string url = Soap.Url(args.Length > 0 ? args[0] : Leer("Servidor (IP, Enter = localhost)"));
R S<R>(Func<ITicketPremium, R> f) => Soap.Llamar(url, f);
Sesion s = null;
List<ItemCompra> carrito = [];

while (true)
{
    try
    {
        if (s == null)
        {
            Titulo("TICKET PREMIUM MONSTER - Mundial de Fútbol 2030");
            var r = S(x => x.Ingresar(Leer("Correo"), Leer("Clave")));
            if (r.Ok) s = r; else Console.WriteLine(r.Mensaje);
            continue;
        }
        Titulo($"{s.Nombre}   |   carrito: {carrito.Count}");
        Console.WriteLine($"1 Partidos y compra  2 Carrito y pago  3 Mis compras  4 Mapa de un partido  5 Cómo llegar al estadio  6 Rutas a otro punto  7 Cerrar sesión  0 Salir");
        switch (Leer("Opción"))
        {
            case "1": Elegir(); break;
            case "2": Pagar(); break;
            case "3": Compras(); break;
            case "4": Mapa(PedirPartido().Codigo); break;
            case "5": Rutas(true); break;
            case "6": Rutas(false); break;
            case "7": s = null; carrito = []; break;
            case "0": return;
        }
    }
    catch (System.ServiceModel.FaultException e) { Console.WriteLine(e.Message); if (e.Message.Contains("Sesion")) s = null; }
    catch (System.ServiceModel.CommunicationException) { Console.WriteLine("No se pudo conectar con " + url); }
    catch (Exception e) when (e is TimeoutException or InvalidOperationException) { Console.WriteLine(e.Message); }
}

Partido PedirPartido()
{
    var lista = S(x => x.Partidos(s.Token));
    Titulo("CATÁLOGO DE PARTIDOS");
    for (int i = 0; i < lista.Count; i++) Console.WriteLine($"{i + 1,3}. {lista[i].FechaHora:dd/MM HH:mm}  {lista[i].Grupo,-14} {lista[i].Local + " vs " + lista[i].Visitante,-40} {lista[i].Estadio}");
    return lista[Math.Clamp(int.TryParse(Leer("Número de partido"), out var n) ? n : 1, 1, lista.Count) - 1];
}

// Mapa de texto: cada asiento es una letra: . libre, * en su carrito, X comprado
void Mapa(string partido)
{
    var asientos = S(x => x.Asientos(s.Token, partido));
    foreach (var zona in asientos.GroupBy(a => a.LocalidadCodigo).OrderBy(g => g.Key))
    {
        Console.WriteLine($"\n[{zona.Key[^1]}] {zona.First().Localidad}  ${zona.First().Precio:0.00}");
        foreach (var fila in zona.GroupBy(a => a.Fila).OrderBy(g => g.Key))
        {
            Console.Write($"  {fila.Key}  ");
            foreach (var a in fila.OrderBy(a => a.Numero))
            {
                bool mio = carrito.Any(c => c.AsientoCodigo == a.Codigo);
                Console.ForegroundColor = a.Estado != "LIBRE" ? ConsoleColor.DarkGray : mio ? ConsoleColor.Yellow : ConsoleColor.Green;
                Console.Write(a.Estado != "LIBRE" ? " X" : mio ? " *" : " .");
            }
            Console.ResetColor(); Console.WriteLine();
        }
    }
    foreach (var a in asientos.Where(a => a.Factura != null).OrderBy(a => a.LocalidadCodigo).ThenBy(a => a.Fila).ThenBy(a => a.Numero))
        Console.WriteLine($"  {a.Localidad} {a.Fila}{a.Numero}: {a.Ocupante} (compró {a.Comprador}, {a.Factura})");
}

void Elegir()
{
    var p = PedirPartido();
    while (true)
    {
        Mapa(p.Codigo);
        Console.WriteLine("\nLocalidades: 1 Palco Norte, 2 Palco Sur, 3 Tribuna, 4 General Norte, 5 General Sur");
        string loc = Leer("Localidad (Enter = terminar este partido)");
        if (loc == "") return;
        if (!int.TryParse(Leer("Cuántas entradas"), out int cuantas) || cuantas < 1) continue;
        var libres = S(x => x.Asientos(s.Token, p.Codigo)).Where(a => a.Estado == "LIBRE" && a.LocalidadCodigo.EndsWith("-" + loc) && carrito.All(c => c.AsientoCodigo != a.Codigo))
            .OrderBy(a => a.Fila).ThenBy(a => a.Numero).Take(cuantas).ToList();
        foreach (var a in libres)
        {
            Console.WriteLine($"Asiento {a.Localidad} {a.Fila}{a.Numero}");
            carrito.Add(new ItemCompra { PartidoCodigo = p.Codigo, AsientoCodigo = a.Codigo, Nombre = Leer("  Nombre de quien ocupa"), Apellido = Leer("  Apellido"), Documento = "" });
        }
    }
}

void Pagar()
{
    int quitados = Carritos.Depurar(carrito, p => S(x => x.Asientos(s.Token, p)));
    if (quitados > 0) Console.WriteLine($"Se quitaron {quitados} asiento(s) ya comprados.");
    if (carrito.Count == 0) { Console.WriteLine("Carrito vacío."); return; }
    foreach (var i in carrito) Console.WriteLine($"  {i.PartidoCodigo} {i.AsientoCodigo} - {i.Nombre} {i.Apellido}");
    string op = Leer("1 Efectivo (12% desc.)  2 Crédito directo  3 Vaciar carrito  Enter volver");
    if (op == "3") { carrito = []; return; }
    if (op is not ("1" or "2")) return;
    string forma = op == "1" ? "EFECTIVO" : "CREDITO";
    var t = S(x => x.Cotizar(s.Token, carrito, forma));
    Console.WriteLine($"Subtotal {t.Subtotal:0.00}  Descuento {t.Descuento:0.00}  IVA {t.Iva:0.00}  TOTAL {t.Total:0.00}");
    int plazo = op == "2" && int.TryParse(Leer("Plazo en meses (3 a 18)"), out var m) ? m : 0;
    if (Leer("Confirmar compra (s/n)") != "s") return;
    var r = S(x => x.Comprar(s.Token, carrito, forma, plazo));
    Console.WriteLine(r.Mensaje);
    if (!r.Ok) return;
    carrito = [];
    if (r.CodigoQr != null) Cobrar(r.Factura.Numero);
    Amortizacion(r.Factura);
}

void Amortizacion(Factura f)
{
    if (f.CreditoCodigo == 0) return;
    Console.WriteLine("# Cuota | Valor | Interés | Capital | Saldo");
    foreach (var q in S(x => x.Amortizacion(s.Token, f.CreditoCodigo)))
        Console.WriteLine($"{q.Numero,7} | {q.Valor,8:0.00} | {q.Interes,6:0.00} | {q.Capital,8:0.00} | {q.Saldo,8:0.00}");
}

void Compras()
{
    var lista = S(x => x.MisCompras(s.Token));
    if (lista.Count == 0) { Console.WriteLine("Sin compras."); return; }
    Titulo("MIS COMPRAS");
    Console.WriteLine($"{"#",3}  {"Factura",-22}{"Partido",-40}{"Forma",-10}{"Estado",-11}{"Total",9}");
    for (int i = 0; i < lista.Count; i++) Console.WriteLine($"{i + 1,3}. {lista[i].Numero,-22}{lista[i].Partido,-40}{lista[i].FormaPago,-10}{lista[i].Estado,-11}{lista[i].Totales.Total,9:0.00}");
    if (!int.TryParse(Leer("Ver factura (Enter = volver)"), out var n) || n < 1 || n > lista.Count) return;
    var f = lista[n - 1];
    Console.WriteLine($"\n{f.Cliente} compró - {f.Numero}");
    foreach (var p in f.Lineas.GroupBy(l => l.Partido))
    {
        Console.WriteLine(p.Key);
        foreach (var l in p.GroupBy(l => l.Localidad)) Console.WriteLine($"  {l.Key} ({l.Count()}): {string.Join(" | ", l.Select(x => x.Asiento + " " + x.Ocupante))}");
    }
    Amortizacion(f);
    string moneda = Leer("Convertir el total a (EUR, GBP, MXN... Enter = no)");
    if (moneda != "") Console.WriteLine(S(x => x.Convertir(f.Totales.Total, moneda)).Mensaje);
    if (f.Estado == "PENDIENTE") Cobrar(f.Numero);
}

// QR en la terminal (y como PNG) que abre la caja en el celular
void Cobrar(string factura)
{
    var enlace = S(x => x.EnlacePago(s.Token, factura));
    using (var g = new QRCoder.QRCodeGenerator())
    using (var datos = g.CreateQrCode(enlace, QRCoder.QRCodeGenerator.ECCLevel.L))
        Console.WriteLine(new QRCoder.AsciiQRCode(datos).GetGraphicSmall());
    var png = Path.GetFullPath(factura + "_QR.png");
    File.WriteAllBytes(png, S(x => x.Qr(s.Token, factura)));
    Console.WriteLine($"Escanee el QR con el celular (misma red) y confirme en la caja.\nImagen: {png}\nSin celular abra: {enlace}");
    Leer("Presione Enter después de pagar");
    Console.WriteLine("Estado: " + S(x => x.MisCompras(s.Token)).First(f => f.Numero == factura).Estado);
}

Lugar PedirLugar(string etiqueta, List<Lugar> lugares)
{
    var t = Leer(etiqueta + " (número de la lista o latitud,longitud)");
    var v = t.Split(',');
    if (v.Length == 2 && double.TryParse(v[0], NumberStyles.Float, CultureInfo.InvariantCulture, out var a) && double.TryParse(v[1], NumberStyles.Float, CultureInfo.InvariantCulture, out var o))
        return new Lugar { Nombre = t, Latitud = a, Longitud = o };
    return lugares[Math.Clamp(int.TryParse(t, out var n) ? n : 1, 1, lugares.Count) - 1];
}

void Rutas(bool alEstadio)
{
    var partido = alEstadio ? PedirPartido() : null;
    var lugares = Lugares.Todos(S(x => x.Partidos(s.Token)));
    for (int i = 0; i < lugares.Count; i++) Console.WriteLine($"{i + 1,3}. {lugares[i]}");
    var origen = PedirLugar("Partida", lugares);
    var destino = alEstadio ? Lugares.Estadio(partido) : PedirLugar("Destino", lugares);
    var rutas = S(x => x.RutasPuntos(s.Token, origen.Latitud, origen.Longitud, destino.Latitud, destino.Longitud));
    if (rutas.Count == 0) Console.WriteLine("No hay camino por carretera entre esos puntos.");
    foreach (var r in rutas)
    {
        Console.WriteLine(r);
        if (r.Numero == 1) foreach (var i in r.Indicaciones) Console.WriteLine("   - " + i);
    }
}
