using TicketPremium.Comun;
namespace TicketPremium.Movil;

public class App : Application
{
    public static string Url; public static Sesion Sesion; public static List<Partido> Partidos;
    public static readonly List<ItemCompra> Carrito = [];
    /// <summary>Factura en efectivo recien hecha: "Mis compras" la abre para mostrar su QR.</summary>
    public static string PorPagar;
    public static Task<R> S<R>(Func<ITicketPremium, R> f) { var u = Url; return Task.Run(() => Soap.Llamar(u, f)); }
    protected override Window CreateWindow(IActivationState s)
    {
        Resources.Add(Estilo<ContentPage>((VisualElement.BackgroundColorProperty, Ui.Fondo)));
        Resources.Add(Estilo<Label>((Label.TextColorProperty, Ui.Claro)));
        Resources.Add(Estilo<Button>((Button.BackgroundColorProperty, Ui.Oro), (Button.TextColorProperty, Ui.Fondo), (Button.FontAttributesProperty, FontAttributes.Bold)));
        Resources.Add(Estilo<Entry>((Entry.TextColorProperty, Ui.Claro), (Entry.PlaceholderColorProperty, Color.FromArgb("#8FA0C2")), (VisualElement.BackgroundColorProperty, Ui.Caja)));
        Resources.Add(Estilo<Picker>((Picker.TextColorProperty, Ui.Claro), (Picker.TitleColorProperty, Color.FromArgb("#8FA0C2")), (VisualElement.BackgroundColorProperty, Ui.Caja)));
        return new(new Ingreso());
    }
    static Style Estilo<T>(params (BindableProperty p, object v)[] valores)
    {
        var e = new Style(typeof(T)) { ApplyToDerivedTypes = true };
        foreach (var (p, v) in valores) e.Setters.Add(new Setter { Property = p, Value = v });
        return e;
    }
}

static class Ui
{
    public static readonly Color Fondo = Color.FromArgb("#0A1326"), Caja = Color.FromArgb("#132546"), Oro = Color.FromArgb("#D4AF55"), Claro = Color.FromArgb("#E8EDF7");
    public static Label Titulo(string t, double tam = 24) => new() { Text = t, TextColor = Oro, FontSize = tam, FontAttributes = FontAttributes.Bold, HorizontalTextAlignment = TextAlignment.Center };
    public static Border Marco(params View[] hijos)
    {
        var p = new VerticalStackLayout { Spacing = 6 };
        foreach (var h in hijos) p.Add(h);
        return new Border { BackgroundColor = Caja, Stroke = Color.FromArgb("#27406F"), Padding = 12, StrokeShape = new Microsoft.Maui.Controls.Shapes.RoundRectangle { CornerRadius = 12 }, Content = p };
    }
    public static View Versus(Partido p)
    {
        VerticalStackLayout Equipo(string n) => new() { WidthRequest = 120, Children = { new Image { Source = ImageSource.FromUri(new Uri(Banderas.Url(n))), HeightRequest = 34 }, new Label { Text = n, HorizontalTextAlignment = TextAlignment.Center, FontAttributes = FontAttributes.Bold } } };
        return new HorizontalStackLayout { HorizontalOptions = LayoutOptions.Center, Children = { Equipo(p.Local), Titulo("VS", 20), Equipo(p.Visitante) } };
    }
    public static Button Boton(Page pagina, string texto, Func<Task> accion)
    {
        var b = new Button { Text = texto };
        b.Clicked += async (_, _) => { b.IsEnabled = false; b.Text = "Cargando..."; await Seguro(pagina, accion); b.Text = texto; b.IsEnabled = true; };
        return b;
    }
    public static async Task Seguro(Page pagina, Func<Task> accion)
    {
        try { await accion(); }
        catch (System.ServiceModel.FaultException e) { await pagina.DisplayAlertAsync("TicketPremium", e.Message, "OK"); }
        catch (Exception e) { await pagina.DisplayAlertAsync("TicketPremium", "No se pudo completar: " + e.Message, "OK"); }
    }
    public static Label Texto(string t = "") => new() { Text = t };

    public static Border Boleto(Factura f, LineaFactura l, Partido p)
    {
        Label T(string t, double tam = 14, Color c = null) => new() { Text = t, FontSize = tam, TextColor = c ?? Claro };
        var suave = Color.FromArgb("#8FA0C2");
        var precio = T($"${l.Precio:0.00}", 22, Oro); precio.FontAttributes = FontAttributes.Bold; precio.HorizontalOptions = LayoutOptions.End;
        var borde = Marco(T("#" + f.Numero, 11, Oro), p == null ? T(l.Partido, 16) : T($"{p.Local}  VS  {p.Visitante}", 17),
            T(p?.Grupo ?? "", 12, suave), T("ASIENTO", 10, suave), T(l.Asiento, 18), T("OCUPA", 10, suave), T(l.Ocupante), T("LOCALIDAD", 10, suave), T(l.Localidad),
            T("ESTADIO", 10, suave), T(p?.Estadio ?? ""), T($"{f.Fecha:dd/MM/yyyy HH:mm} · {f.FormaPago} · {f.Estado}", 11, f.Estado == "PAGADA" ? Color.FromArgb("#66BB6A") : Color.FromArgb("#F9A825")), precio);
        borde.Stroke = Oro;
        return borde;
    }
    public static ScrollView Pila(params View[] hijos)
    {
        var p = new VerticalStackLayout { Padding = 12, Spacing = 8 };
        foreach (var h in hijos) p.Add(h);
        return new ScrollView { Content = p };
    }
    public static HtmlWebViewSource Html(string cuerpo) => new() { Html = Mapas.Pagina(cuerpo), BaseUrl = "https://ticketpremium.local/" };
}

class Ingreso : ContentPage
{
    public Ingreso()
    {
        var correo = new Entry { Placeholder = "Correo", Keyboard = Keyboard.Email };
        var clave = new Entry { Placeholder = "Clave", IsPassword = true };
        var servidor = new Entry { Placeholder = "Servidor (IP)", Text = Preferences.Get("servidor", "10.40.3.121") };
        Content = Ui.Pila(Ui.Titulo("MUNDIAL DE FÚTBOL 2030", 28), Ui.Titulo("Ticket Premium Monster", 16), correo, clave, servidor, Ui.Boton(this, "Ingresar", async () =>
        {
            App.Url = Soap.Url(servidor.Text);
            string c = correo.Text, k = clave.Text;
            var r = await App.S(x => x.Ingresar(c, k));
            if (!r.Ok) { await DisplayAlertAsync("TicketPremium", r.Mensaje, "OK"); return; }
            Preferences.Set("servidor", servidor.Text);
            App.Sesion = r; App.Carrito.Clear();
            App.Partidos = await App.S(x => x.Partidos(r.Token));
            Window.Page = new TabbedPage { BarBackgroundColor = Ui.Caja, SelectedTabColor = Ui.Oro, UnselectedTabColor = Ui.Claro, Children = {
                new NavigationPage(new ListaPartidos()) { Title = "Partidos", BarBackgroundColor = Ui.Caja, BarTextColor = Ui.Oro }, new Carrito(), new Compras(), new Rutas(true), new Rutas(false) } };
        }));
    }
}

class ListaPartidos : ContentPage
{
    public ListaPartidos()
    {
        Title = "Catálogo de partidos";
        var filas = new List<View> { Ui.Titulo("CATÁLOGO DE PARTIDOS") };
        foreach (var p in App.Partidos)
            filas.Add(Ui.Marco(Ui.Versus(p), new Label { Text = $"{p.Grupo} · {p.Estadio} · {p.FechaHora:dd/MM HH:mm}", TextColor = Ui.Oro, HorizontalTextAlignment = TextAlignment.Center },
                Ui.Boton(this, "Ver asientos", () => Navigation.PushAsync(new Asientos(p)))));
        Content = Ui.Pila([.. filas]);
    }
}

class Asientos : ContentPage
{
    public Asientos(Partido p)
    {
        Title = "Asientos";
        var info = Ui.Texto("Toque los asientos verdes para agregarlos.");
        var mapa = new WebView { HeightRequest = 330 };
        var total = Ui.Titulo("", 16);
        mapa.Navigating += (_, e) =>
        {
            if (!e.Url.StartsWith("https://asiento.local/")) return;
            e.Cancel = true;
            var codigo = e.Url.Split('/')[^1];
            if (App.Carrito.RemoveAll(i => i.AsientoCodigo == codigo) == 0)
                App.Carrito.Add(new ItemCompra { PartidoCodigo = p.Codigo, AsientoCodigo = codigo, Nombre = "", Apellido = "", Documento = "" });
            total.Text = $"🛒 {App.Carrito.Count} entrada(s) en el carrito";
        };
        Loaded += async (_, _) => await Ui.Seguro(this, async () =>
        {
            var asientos = await App.S(x => x.Asientos(App.Sesion.Token, p.Codigo));
            info.Text = string.Join("\n", await App.S(x => x.Localidades(App.Sesion.Token, p.Codigo)));
            mapa.Source = Ui.Html(Mapas.Estadio(asientos, App.Carrito.Select(i => i.AsientoCodigo)));
        });
        Content = Ui.Pila(Ui.Versus(p), Ui.Titulo(p.Grupo, 16), mapa, total, Ui.Marco(info));
    }
}

class Carrito : ContentPage
{
    readonly VerticalStackLayout filas = new() { Spacing = 6 };
    public Carrito()
    {
        Title = "Carrito";
        var forma = new Picker { Title = "Forma de pago", ItemsSource = new[] { "EFECTIVO", "CREDITO" }, SelectedIndex = 0 };
        var plazo = new Entry { Text = "12", Keyboard = Keyboard.Numeric, Placeholder = "Plazo en meses (3 a 18)" };
        var total = Ui.Texto();
        string Forma() => (string)forma.SelectedItem;
        var textoPlazo = Ui.Texto("Plazo del crédito (3 a 18 meses)");
        textoPlazo.IsVisible = plazo.IsVisible = false;
        forma.SelectedIndexChanged += (_, _) => { textoPlazo.IsVisible = plazo.IsVisible = Forma() == "CREDITO"; total.Text = ""; };
        Content = Ui.Pila(filas, forma, textoPlazo, plazo,
            Ui.Boton(this, "Calcular total", async () => { var f = Forma(); var t = await App.S(x => x.Cotizar(App.Sesion.Token, App.Carrito, f));
                total.Text = $"Subtotal ${t.Subtotal:0.00}\nDescuento ${t.Descuento:0.00}\nIVA ${t.Iva:0.00}\nTOTAL ${t.Total:0.00}"; }),
            total,
            Ui.Boton(this, "Comprar", async () =>
            {
                var f = Forma(); int.TryParse(plazo.Text, out var m);
                var r = await App.S(x => x.Comprar(App.Sesion.Token, App.Carrito, f, m));
                await DisplayAlertAsync("TicketPremium", r.Mensaje, "OK");
                if (!r.Ok) return;
                App.Carrito.Clear(); total.Text = "Vea la factura en Mis compras."; Llenar();
                if (r.CodigoQr != null && Parent is TabbedPage tabs) { App.PorPagar = r.Factura.Numero; tabs.CurrentPage = tabs.Children[2]; }
            }),
            Ui.Boton(this, "Vaciar", () => { App.Carrito.Clear(); total.Text = ""; Llenar(); return Task.CompletedTask; }));
    }
    void Llenar()
    {
        filas.Clear();
        foreach (var i in App.Carrito)
        {
            var nombre = new Entry { Placeholder = "Nombre de quien ocupa", Text = i.Nombre };
            var apellido = new Entry { Placeholder = "Apellido", Text = i.Apellido };
            nombre.TextChanged += (_, e) => i.Nombre = e.NewTextValue;
            apellido.TextChanged += (_, e) => i.Apellido = e.NewTextValue;
            filas.Add(Ui.Texto($"{i.PartidoCodigo} · {i.AsientoCodigo}")); filas.Add(nombre); filas.Add(apellido);
        }
    }
    protected override async void OnAppearing()
    {
        Llenar();
        await Ui.Seguro(this, async () =>
        {
            var u = App.Url; var token = App.Sesion.Token;
            if (await Task.Run(() => Carritos.Depurar(App.Carrito, p => Soap.Llamar<ITicketPremium, List<Asiento>>(u, x => x.Asientos(token, p)))) > 0) Llenar();
        });
    }
}

class Compras : ContentPage
{
    public Compras()
    {
        Title = "Mis compras";
        var lista = new Picker { Title = "Factura", ItemDisplayBinding = new Binding("Partido") };
        var detalle = Ui.Texto();
        var qr = new Image { HeightRequest = 180 };
        var ayuda = Ui.Texto("Escanee el QR con la cámara (misma red) o toque Abrir caja.");
        var mapas = new VerticalStackLayout();
        var moneda = new Picker { ItemsSource = new[] { "USD", "EUR", "GBP", "MXN", "CAD" }, SelectedIndex = 0 };
        var convertido = Ui.Texto();
        Factura f = null;
        var boletos = new VerticalStackLayout { Spacing = 10 };
        lista.IsVisible = false; // guarda la factura elegida; a la vista estan los boletos
        async Task Cargar()
        {
            // Vuelve a elegir la misma factura para que el detalle muestre su estado nuevo.
            var numero = (lista.SelectedItem as Factura)?.Numero;
            var nuevas = await App.S(x => x.MisCompras(App.Sesion.Token));
            lista.SelectedIndex = -1; lista.ItemsSource = nuevas;
            boletos.Clear();
            foreach (var factura in nuevas)
                foreach (var linea in factura.Lineas)
                {
                    var boleto = Ui.Boleto(factura, linea, App.Partidos.FirstOrDefault(p => p.Codigo == linea.PartidoCodigo));
                    var toque = new TapGestureRecognizer();
                    toque.Tapped += async (_, _) => { lista.SelectedItem = factura; if (Content is ScrollView sv) await sv.ScrollToAsync(0, 0, true); };
                    boleto.GestureRecognizers.Add(toque);
                    boletos.Add(boleto);
                }
            if (nuevas.Count == 0) boletos.Add(Ui.Texto("Todavía no tiene compras."));
            if (numero != null) lista.SelectedItem = nuevas.FirstOrDefault(x => x.Numero == numero);
        }
        Appearing += async (_, _) => await Ui.Seguro(this, async () =>
        {
            var pendiente = App.PorPagar; App.PorPagar = null;
            lista.Title = "Cargando facturas...";
            await Cargar();
            lista.Title = "Factura";
            if (pendiente != null) lista.SelectedItem = ((List<Factura>)lista.ItemsSource).FirstOrDefault(x => x.Numero == pendiente);
        });
        var confirmar = Ui.Boton(this, "Abrir caja", async () =>
        {
            var n = f.Numero;
            await Launcher.OpenAsync(await App.S(x => x.EnlacePago(App.Sesion.Token, n)));
        });
        var actualizar = Ui.Boton(this, "Ya pagué, actualizar", Cargar);
        ayuda.IsVisible = qr.IsVisible = confirmar.IsVisible = actualizar.IsVisible = false;
        lista.SelectedIndexChanged += async (_, _) => await Ui.Seguro(this, async () =>
        {
            f = lista.SelectedItem as Factura; if (f == null) return;
            var actual = f;
            detalle.Text = "Cargando la factura y los mapas..."; mapas.Clear();
            var texto = $"{f.Cliente} compró\n{f.FormaPago} · {f.Estado} · Total ${f.Totales.Total:0.00}\n" + string.Join("\n", f.Lineas.GroupBy(l => l.Partido).Select(p =>
                p.Key + "\n" + string.Join("\n", p.GroupBy(l => l.Localidad).Select(l => $"  {l.Key} ({l.Count()}): " + string.Join(", ", l.Select(x => x.Asiento + " " + x.Ocupante))))));
            if (actual.CreditoCodigo > 0)
                texto += "\n\nAmortización (# | cuota | interés | capital | saldo)\n" + string.Join("\n", (await App.S(x => x.Amortizacion(App.Sesion.Token, actual.CreditoCodigo)))
                    .Select(q => $"{q.Numero} | {q.Valor:0.00} | {q.Interes:0.00} | {q.Capital:0.00} | {q.Saldo:0.00}"));
            detalle.Text = texto;
            ayuda.IsVisible = qr.IsVisible = confirmar.IsVisible = actualizar.IsVisible = actual.Estado == "PENDIENTE";
            if (actual.Estado == "PENDIENTE")
            {
                var png = await App.S(x => x.Qr(App.Sesion.Token, actual.Numero));
                qr.Source = ImageSource.FromStream(() => new MemoryStream(png));
            }
            mapas.Clear();
            foreach (var id in actual.Lineas.Select(l => l.PartidoCodigo).Distinct())
            {
                var p = App.Partidos.FirstOrDefault(x => x.Codigo == id); if (p == null) continue;
                var asientos = await App.S(x => x.Asientos(App.Sesion.Token, id));
                var web = new WebView { HeightRequest = 480, Source = Ui.Html(Mapas.Estadio(asientos, [])) };
                web.Navigating += (_, e) => { if (e.Url.StartsWith("https://asiento.local/")) e.Cancel = true; };
                mapas.Add(Ui.Texto($"{p.Grupo}: {p.Local} vs {p.Visitante} - {p.Estadio}")); mapas.Add(web);
            }
        });
        Content = Ui.Pila(Ui.Titulo("MIS COMPRAS"), Ui.Boton(this, "Cargar mis compras", Cargar), lista, ayuda, qr, confirmar, actualizar, detalle, moneda,
            Ui.Boton(this, "Convertir total", async () => { if (f == null) return; var t = f.Totales.Total; var m = (string)moneda.SelectedItem; convertido.Text = (await App.S(x => x.Convertir(t, m))).Mensaje; }),
            convertido, mapas, boletos);
    }
}

class Rutas : ContentPage
{
    public Rutas(bool alEstadio)
    {
        Title = alEstadio ? "Cómo llegar" : "Rutas";
        var lista = new Picker { Title = "Partido", ItemsSource = App.Partidos, IsVisible = alEstadio };
        var mapa = new WebView { HeightRequest = 430, BackgroundColor = Ui.Caja };
        var texto = Ui.Texto("Toque el mapa para elegir " + (alEstadio ? "su punto de partida." : "partida y destino."));
        Lugar origen = null, destino = null;
        void Dibujar(List<Ruta> rutas) => mapa.Source = Ui.Html(Mapas.Navegador(Lugares.Todos(App.Partidos), origen, destino, rutas, alEstadio));
        mapa.Navigating += async (_, e) =>
        {
            if (!e.Url.StartsWith("https://ruta.local/")) return;
            e.Cancel = true;
            await Ui.Seguro(this, async () =>
            {
                var v = Uri.UnescapeDataString(e.Url.Split('/')[^1]).Split(',').Select(t => double.Parse(t, System.Globalization.CultureInfo.InvariantCulture)).ToArray();
                origen = new Lugar { Nombre = "Partida", Latitud = v[0], Longitud = v[1] };
                destino = new Lugar { Nombre = "Destino", Latitud = v[2], Longitud = v[3] };
                texto.Text = "Calculando la ruta...";
                var r = await App.S(x => x.RutasPuntos(App.Sesion.Token, v[0], v[1], v[2], v[3]));
                texto.Text = r.Count == 0 ? "No hay camino por carretera entre esos puntos." : string.Join("\n", r) + "\n\n" + string.Join("\n", r[0].Indicaciones);
                Dibujar(r);
            });
        };
        lista.SelectedIndexChanged += (_, _) => { if (lista.SelectedItem is Partido p) { origen = null; destino = Lugares.Estadio(p); Dibujar([]); } };
        if (alEstadio) lista.SelectedIndex = 0; else Dibujar([]);
        Content = Ui.Pila(lista, mapa, texto);
    }
}
