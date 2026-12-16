using System.Data;
using System.Globalization;
using System.IO;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Media.Imaging;
using Microsoft.Web.WebView2.Wpf;
using TicketPremium.Comun;

static class Programa
{
    [STAThread]
    static void Main()
    {
        var app = new Application { ShutdownMode = ShutdownMode.OnMainWindowClose };
        app.Resources.MergedDictionaries.Add(Ui.Estilos());
        app.Run(new Ventana());
    }
}

partial class Ventana : Window
{
    string url; Sesion s;
    readonly List<ItemCompra> carrito = [];
    TabControl pestanas; string porPagar;
    Task<R> S<R>(Func<ITicketPremium, R> f) { var u = url; return Task.Run(() => Soap.Llamar(u, f)); }

    public Ventana() { Title = "Ticket Premium Monster - Mundial 2030 (Marcillo Jhordy)"; Width = 1280; Height = 800; Background = Ui.Fondo; WindowStartupLocation = WindowStartupLocation.CenterScreen; Ingreso(); }

    void Ingreso()
    {
        var correo = new TextBox { Margin = new Thickness(4) };
        var clave = new PasswordBox { Margin = new Thickness(4) };
        var servidor = new TextBox { Text = url ?? "localhost", Margin = new Thickness(4) };
        var p = new StackPanel { Width = 320, VerticalAlignment = VerticalAlignment.Center };
        foreach (UIElement h in new UIElement[] { Ui.Titulo("MUNDIAL DE FÚTBOL 2030", 34), Ui.Texto("Ticket Premium Monster - ingrese para reservar sus boletos"), Ui.Texto("Correo"), correo, Ui.Texto("Clave"), clave, Ui.Texto("Servidor (IP)"), servidor,
            Ui.Boton("Ingresar", async () => {
                url = Soap.Url(servidor.Text); string c = correo.Text, k = clave.Password;
                var r = await S(x => x.Ingresar(c, k));
                if (!r.Ok) { MessageBox.Show(r.Mensaje); return; }
                s = r; await Principal(); }) }) p.Children.Add(h);
        Content = p;
    }

    async Task Principal()
    {
        var pestanas = this.pestanas = new TabControl();
        void Agregar(string titulo, UIElement c) => pestanas.Items.Add(new TabItem { Header = titulo, Content = c });
        var partidos = await S(x => x.Partidos(s.Token));
        Agregar("Inicio", PanelInicio());
        Agregar("Partidos", PanelPartidos(partidos));
        Agregar("Carrito", PanelCarrito());
        Agregar("Mis compras", PanelCompras(partidos));
        Agregar("Cómo llegar", PanelRutas(partidos, true));
        Agregar("Rutas", PanelRutas(partidos, false));
        if (s.Rol == "ADMIN") { Agregar("Administración", await PanelAdmin()); Agregar("Reporte de ventas", PanelReporte(partidos)); }
        Content = Ui.Columna(Ui.Fila(Ui.Titulo("🎟 TICKET PREMIUM MONSTER"), Ui.Texto($"{s.Nombre} ({s.Rol})"), Ui.Boton("Cerrar sesión", () => { s = null; carrito.Clear(); Ingreso(); return Task.CompletedTask; })), pestanas);
    }

    UIElement PanelInicio()
    {
        var texto = new StackPanel { VerticalAlignment = VerticalAlignment.Center, Margin = new Thickness(30) };
        texto.Children.Add(Ui.Titulo("MUNDIAL DE FÚTBOL", 52));
        texto.Children.Add(Ui.Titulo("2030", 52));
        texto.Children.Add(Ui.Texto("Vive la emoción del torneo más grande del planeta. Reserva tus boletos en los estadios más icónicos de Norteamérica."));
        var cifras = new WrapPanel { Margin = new Thickness(0, 16, 0, 16) };
        foreach (var (n, t) in new[] { (3, "Países sede"), (48, "Selecciones"), (104, "Partidos"), (16, "Estadios") })
            cifras.Children.Add(new StackPanel { Margin = new Thickness(0, 0, 30, 0), Children = { Ui.Titulo(n.ToString(), 40), Ui.Texto(t) } });
        texto.Children.Add(cifras);
        var boton = Ui.Boton("VER PARTIDOS DISPONIBLES", () => { pestanas.SelectedIndex = 1; return Task.CompletedTask; });
        boton.HorizontalAlignment = HorizontalAlignment.Left;
        texto.Children.Add(boton);
        var rejilla = new Grid();
        rejilla.ColumnDefinitions.Add(new ColumnDefinition()); rejilla.ColumnDefinitions.Add(new ColumnDefinition());
        rejilla.Children.Add(texto);
        var ruta = Path.Combine(AppContext.BaseDirectory, "portada.png");
        if (File.Exists(ruta))
        {
            var foto = new Image { Source = new BitmapImage(new Uri(ruta)), Margin = new Thickness(20), MaxHeight = 520 };
            Grid.SetColumn(foto, 1); rejilla.Children.Add(foto);
        }
        return new Border { Background = Ui.Caja, CornerRadius = new CornerRadius(12), Margin = new Thickness(10), Child = rejilla };
    }

    UIElement PanelPartidos(List<Partido> partidos)
    {
        var lista = new ListBox { ItemsPanel = new ItemsPanelTemplate(new FrameworkElementFactory(typeof(WrapPanel))) };
        ScrollViewer.SetHorizontalScrollBarVisibility(lista, ScrollBarVisibility.Disabled);
        foreach (var p in partidos) lista.Items.Add(new ListBoxItem { Content = Ui.Tarjeta(p), Tag = p, Width = 320, Padding = new Thickness(1) });
        var info = Ui.Texto("Haga clic en los asientos verdes.");
        var entradas = new StackPanel();
        var mapa = new WebView2 { DefaultBackgroundColor = System.Drawing.Color.FromArgb(10, 19, 38) };
        Partido actual = null;
        List<Asiento> asientos = [];
        bool conectado = false;
        void Pintar()
        {
            entradas.Children.Clear();
            entradas.Children.Add(Ui.Titulo("TUS ENTRADAS", 20));
            foreach (var i in carrito)
            {
                var a = asientos.FirstOrDefault(x => x.Codigo == i.AsientoCodigo);
                entradas.Children.Add(Ui.Texto(a == null ? $"{i.PartidoCodigo} · {i.AsientoCodigo}" : $"{a.Localidad} {a.Fila}{a.Numero}  ${a.Precio:0.00}"));
            }
            entradas.Children.Add(Ui.Texto(carrito.Count == 0 ? "Sin asientos seleccionados." : $"{carrito.Count} entrada(s). Pague en la pestaña Carrito."));
        }
        async Task Mostrar()
        {
            actual = (lista.SelectedItem as ListBoxItem)?.Tag as Partido; if (actual == null) return;
            var id = actual.Codigo;
            asientos = await S(x => x.Asientos(s.Token, id));
            var locs = await S(x => x.Localidades(s.Token, id));
            await Ui.Listo(mapa);
            if (!conectado)
            {
                conectado = true;
                mapa.CoreWebView2.WebMessageReceived += (_, a) =>
                {
                    var codigo = a.TryGetWebMessageAsString();
                    if (carrito.RemoveAll(i => i.AsientoCodigo == codigo) == 0)
                        carrito.Add(new ItemCompra { PartidoCodigo = actual.Codigo, AsientoCodigo = codigo, Nombre = "", Apellido = "", Documento = "" });
                    Pintar();
                };
            }
            info.Text = $"{actual.Grupo}: {actual.Local} vs {actual.Visitante}   |   " + string.Join("   |   ", locs);
            mapa.NavigateToString(Mapas.Pagina(Mapas.Estadio(asientos, carrito.Select(i => i.AsientoCodigo))));
            Pintar();
        }
        var vista = new DockPanel { Visibility = Visibility.Collapsed };
        var panel = new Grid();
        lista.SelectionChanged += async (_, _) =>
        {
            if (lista.SelectedItem == null) return;
            lista.Visibility = Visibility.Collapsed; vista.Visibility = Visibility.Visible;
            try { await Mostrar(); } catch (Exception e) { MessageBox.Show(e.Message); }
        };
        panel.IsVisibleChanged += async (_, _) => { if (panel.IsVisible && vista.Visibility == Visibility.Visible) try { await Mostrar(); } catch (Exception e) { MessageBox.Show(e.Message); } };
        var volver = Ui.Fila(Ui.Boton("← Volver a los partidos", () => { lista.SelectedItem = null; vista.Visibility = Visibility.Collapsed; lista.Visibility = Visibility.Visible; return Task.CompletedTask; }));
        var derecha = new Border { Width = 230, Background = Ui.Caja, CornerRadius = new CornerRadius(10), Padding = new Thickness(8), Margin = new Thickness(6), Child = new ScrollViewer { Content = entradas } };
        DockPanel.SetDock(volver, Dock.Top); DockPanel.SetDock(derecha, Dock.Right);
        vista.Children.Add(volver); vista.Children.Add(derecha); vista.Children.Add(Ui.Columna(info, mapa));
        panel.Children.Add(lista); panel.Children.Add(vista);
        Pintar();
        return panel;
    }

    UIElement PanelCarrito()
    {
        var tabla = new DataGrid { AutoGenerateColumns = false, CanUserAddRows = false, Height = 420 };
        foreach (var (titulo, campo, fijo) in new[] { ("Partido", "PartidoCodigo", true), ("Asiento", "AsientoCodigo", true), ("Nombre de quien ocupa", "Nombre", false), ("Apellido", "Apellido", false) })
            tabla.Columns.Add(new DataGridTextColumn { Header = titulo, IsReadOnly = fijo, Width = new DataGridLength(1, DataGridLengthUnitType.Star),
                Binding = new System.Windows.Data.Binding(campo) { UpdateSourceTrigger = System.Windows.Data.UpdateSourceTrigger.PropertyChanged } });
        var edicion = new Style(typeof(TextBox)); edicion.Setters.Add(new Setter(TextBox.ForegroundProperty, System.Windows.Media.Brushes.Black));
        foreach (var c in tabla.Columns.OfType<DataGridTextColumn>()) c.EditingElementStyle = edicion;
        var forma = new ComboBox { ItemsSource = new[] { "EFECTIVO", "CREDITO" }, SelectedIndex = 0, Width = 120, Margin = new Thickness(4) };
        var plazo = new TextBox { Text = "12", Width = 40, Margin = new Thickness(4) };
        var total = Ui.Texto();
        var textoPlazo = Ui.Texto("Plazo (3 a 18 meses)");
        textoPlazo.Visibility = plazo.Visibility = Visibility.Collapsed;
        forma.SelectionChanged += (_, _) => { textoPlazo.Visibility = plazo.Visibility = (string)forma.SelectedItem == "CREDITO" ? Visibility.Visible : Visibility.Collapsed; total.Text = ""; };
        void Refrescar() { tabla.ItemsSource = null; tabla.ItemsSource = carrito; }
        string Forma() => (string)forma.SelectedItem;
        tabla.IsVisibleChanged += async (_, _) =>
        {
            if (!tabla.IsVisible) return;
            Refrescar();
            try
            {
                var u = url; var token = s.Token;
                if (await Task.Run(() => Carritos.Depurar(carrito, p => Soap.Llamar<ITicketPremium, List<Asiento>>(u, x => x.Asientos(token, p)))) > 0) Refrescar();
            }
            catch (Exception e) { MessageBox.Show(e.Message); }
        };
        return new ScrollViewer { Content = new StackPanel { Children = {
            tabla,
            Ui.Fila(Ui.Texto("Forma de pago"), forma, textoPlazo, plazo,
                Ui.Boton("Calcular total", async () => { var f = Forma(); var t = await S(x => x.Cotizar(s.Token, carrito, f));
                    total.Text = $"Subtotal ${t.Subtotal:0.00}   Descuento ${t.Descuento:0.00}   IVA ${t.Iva:0.00}   TOTAL ${t.Total:0.00}"; }),
                Ui.Boton("Comprar", async () => {
                    tabla.CommitEdit(DataGridEditingUnit.Row, true);
                    var f = Forma(); int.TryParse(plazo.Text, out var m);
                    var r = await S(x => x.Comprar(s.Token, carrito, f, m));
                    MessageBox.Show(r.Mensaje);
                    if (r.Ok) { carrito.Clear(); Refrescar(); total.Text = "Vea la factura en Mis compras.";
                        if (r.CodigoQr != null) { porPagar = r.Factura.Numero; pestanas.SelectedIndex = 3; } } }),
                Ui.Boton("Vaciar", () => { carrito.Clear(); Refrescar(); total.Text = ""; return Task.CompletedTask; })),
            total } } };
    }

    UIElement PanelCompras(List<Partido> partidos)
    {
        var facturas = new DataGrid { Height = 150, AutoGenerateColumns = false, IsReadOnly = true, SelectionMode = DataGridSelectionMode.Single };
        foreach (var (titulo, campo) in new[] { ("Factura", "Numero"), ("Partido", "Partido"), ("Fecha", "Fecha"), ("Forma", "FormaPago"), ("Estado", "Estado"), ("Total $", "Totales.Total") })
            facturas.Columns.Add(new DataGridTextColumn { Header = titulo, Binding = new System.Windows.Data.Binding(campo) { Mode = System.Windows.Data.BindingMode.OneWay }, Width = titulo == "Partido" ? new DataGridLength(1, DataGridLengthUnitType.Star) : DataGridLength.Auto });
        var detalle = Ui.Texto();
        var nombres = new DataGrid { AutoGenerateColumns = false, IsReadOnly = true, MaxHeight = 260 };
        foreach (var (titulo, campo) in new[] { ("Partido", "Partido"), ("Localidad", "Localidad"), ("Asiento", "Asiento"), ("Nombre de quien ocupa", "Ocupante"), ("Precio $", "Precio") })
            nombres.Columns.Add(new DataGridTextColumn { Header = titulo, Binding = new System.Windows.Data.Binding(campo), Width = titulo == "Nombre de quien ocupa" ? new DataGridLength(1, DataGridLengthUnitType.Star) : DataGridLength.Auto });
        var cuotas = new DataGrid { IsReadOnly = true, MaxHeight = 200 };
        var qr = new Image { Width = 170, HorizontalAlignment = HorizontalAlignment.Left };
        var pago = Ui.Fila(Ui.Texto("Escanee el QR con el celular (misma red) y confirme en la caja."));
        var cual = new ComboBox { Width = 420, Margin = new Thickness(4) };
        var mapa = new WebView2 { Height = 520 };
        var moneda = new ComboBox { ItemsSource = new[] { "USD", "EUR", "GBP", "MXN", "CAD" }, SelectedIndex = 0, Width = 80, Margin = new Thickness(4) };
        var convertido = Ui.Texto();
        Factura f = null;
        var boletos = new WrapPanel();
        facturas.Visibility = Visibility.Collapsed; // guarda la factura elegida; a la vista estan los boletos

        async Task Cargar()
        {
            var numero = (facturas.SelectedItem as Factura)?.Numero;
            var nuevas = await S(x => x.MisCompras(s.Token));
            facturas.ItemsSource = nuevas;
            boletos.Children.Clear();
            foreach (var factura in nuevas)
                foreach (var linea in factura.Lineas)
                {
                    var boleto = Ui.Boleto(factura, linea, partidos.FirstOrDefault(p => p.Codigo == linea.PartidoCodigo));
                    boleto.MouseLeftButtonUp += (_, _) => { facturas.SelectedItem = factura; detalle.BringIntoView(); };
                    boletos.Children.Add(boleto);
                }
            if (nuevas.Count == 0) boletos.Children.Add(Ui.Texto("Todavía no tiene compras."));
            if (numero != null) facturas.SelectedItem = nuevas.FirstOrDefault(x => x.Numero == numero);
        }
        async Task Mostrar()
        {
            f = (Factura)facturas.SelectedItem; if (f == null) return;
            var actual = f;
            nombres.ItemsSource = f.Lineas;
            detalle.Text = $"{f.Cliente} compró · Factura {f.Numero} · {f.FormaPago} · {f.Estado} · Total ${f.Totales.Total:0.00}\n" + string.Join("\n", f.Lineas.GroupBy(l => l.Partido).Select(p => p.Key + ": " + string.Join(", ", p.GroupBy(l => l.Localidad).Select(g => $"{g.Count()} en {g.Key}"))));
            cuotas.ItemsSource = actual.CreditoCodigo > 0 ? await S(x => x.Amortizacion(s.Token, actual.CreditoCodigo)) : null;
            cuotas.Visibility = actual.CreditoCodigo > 0 ? Visibility.Visible : Visibility.Collapsed;
            pago.Visibility = qr.Visibility = actual.Estado == "PENDIENTE" ? Visibility.Visible : Visibility.Collapsed;
            if (actual.Estado == "PENDIENTE")
            {
                var png = await S(x => x.Qr(s.Token, actual.Numero));
                var img = new BitmapImage(); img.BeginInit(); img.CacheOption = BitmapCacheOption.OnLoad; img.StreamSource = new MemoryStream(png); img.EndInit();
                qr.Source = img;
            }
            cual.ItemsSource = partidos.Where(p => actual.Lineas.Any(l => l.PartidoCodigo == p.Codigo)).ToList();
            cual.SelectedIndex = 0;
        }
        boletos.IsVisibleChanged += async (_, _) =>
        {
            if (!boletos.IsVisible) return;
            try
            {
                var pendiente = porPagar; porPagar = null;
                await Cargar();
                if (pendiente != null) facturas.SelectedItem = ((List<Factura>)facturas.ItemsSource).FirstOrDefault(x => x.Numero == pendiente);
            }
            catch (Exception e) { MessageBox.Show(e.Message); }
        };
        facturas.SelectionChanged += async (_, _) => { try { await Mostrar(); } catch (Exception e) { MessageBox.Show(e.Message); } };
        cual.SelectionChanged += async (_, _) =>
        {
            try
            {
                if (cual.SelectedItem is not Partido p) return;
                var asientos = await S(x => x.Asientos(s.Token, p.Codigo));
                await Ui.Listo(mapa);
                mapa.NavigateToString(Mapas.Pagina(Mapas.Estadio(asientos, [])));
            }
            catch (Exception e) { MessageBox.Show(e.Message); }
        };
        pago.Children.Add(Ui.Boton("Abrir caja en este equipo", async () =>
        {
            var n = f.Numero; var enlace = await S(x => x.EnlacePago(s.Token, n));
            System.Diagnostics.Process.Start(new System.Diagnostics.ProcessStartInfo(enlace) { UseShellExecute = true });
        }));
        pago.Children.Add(Ui.Boton("Ya pagué, actualizar", Cargar));
        pago.Visibility = qr.Visibility = cuotas.Visibility = Visibility.Collapsed;
        return new ScrollViewer { Content = new StackPanel { Children = {
            Ui.Fila(Ui.Boton("Cargar mis compras", Cargar)), facturas, boletos, pago, qr, detalle, nombres,
            Ui.Fila(Ui.Texto("Total en"), moneda, Ui.Boton("Convertir", async () => { if (f == null) return; var t = f.Totales.Total; var m = (string)moneda.SelectedItem; convertido.Text = (await S(x => x.Convertir(t, m))).Mensaje; }), convertido),
            cuotas, Ui.Fila(Ui.Texto("Mapa gráfico del partido"), cual), mapa } } };
    }

    UIElement PanelRutas(List<Partido> partidos, bool alEstadio)
    {
        var lista = new ComboBox { ItemsSource = partidos, Width = 520, Margin = new Thickness(4) };
        var texto = new TextBox { IsReadOnly = true, Height = 150, VerticalScrollBarVisibility = ScrollBarVisibility.Auto };
        var mapa = new WebView2 { Height = 440 };
        Lugar origen = null, destino = null;
        bool conectado = false;
        async Task Dibujar(List<Ruta> rutas)
        {
            await Ui.Listo(mapa);
            if (!conectado)
            {
                conectado = true;
                mapa.CoreWebView2.WebMessageReceived += async (_, a) =>
                {
                    try
                    {
                        var v = a.TryGetWebMessageAsString().Split(',').Select(t => double.Parse(t, CultureInfo.InvariantCulture)).ToArray();
                        origen = new Lugar { Nombre = "Partida", Latitud = v[0], Longitud = v[1] };
                        destino = new Lugar { Nombre = "Destino", Latitud = v[2], Longitud = v[3] };
                        var r = await S(x => x.RutasPuntos(s.Token, v[0], v[1], v[2], v[3]));
                        texto.Text = r.Count == 0 ? "No hay camino por carretera entre esos puntos."
                            : string.Join("\n", r.Select(x => x.ToString())) + "\n\nIndicaciones (ruta 1):\n" + string.Join("\n", r[0].Indicaciones);
                        await Dibujar(r);
                    }
                    catch (Exception e) { MessageBox.Show(e.Message); }
                };
            }
            mapa.NavigateToString(Mapas.Pagina(Mapas.Navegador(Lugares.Todos(partidos), origen, destino, rutas, alEstadio)));
        }
        if (!alEstadio)
        {
            mapa.Loaded += async (_, _) => { try { if (!conectado) await Dibujar([]); } catch (Exception e) { MessageBox.Show(e.Message); } };
            return Ui.Columna(Ui.Texto("Elija partida y destino en el mapa (agencias EurekaBank en azul, estadios en morado)."), mapa, texto);
        }
        lista.SelectionChanged += async (_, _) =>
        {
            if (lista.SelectedItem is not Partido p) return;
            origen = null; destino = Lugares.Estadio(p); texto.Text = "";
            try { await Dibujar([]); } catch (Exception e) { MessageBox.Show(e.Message); }
        };
        return Ui.Columna(Ui.Fila(Ui.Texto("Partido"), lista), mapa, texto);
    }
}
