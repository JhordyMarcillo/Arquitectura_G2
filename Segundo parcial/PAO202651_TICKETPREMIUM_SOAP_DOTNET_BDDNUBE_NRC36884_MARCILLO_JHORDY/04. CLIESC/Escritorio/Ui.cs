using System.IO;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Media;
using Microsoft.Web.WebView2.Core;
using Microsoft.Web.WebView2.Wpf;

static class Ui
{
    public static SolidColorBrush Color(string hex) => new((System.Windows.Media.Color)ColorConverter.ConvertFromString(hex));
    public static readonly SolidColorBrush Fondo = Color("#0A1326"), Caja = Color("#132546"), Oro = Color("#D4AF55"), Claro = Color("#E8EDF7");

    public static TextBlock Titulo(string t, double tam = 24) => new() { Text = t, Foreground = Oro, FontSize = tam, FontWeight = FontWeights.Bold, FontFamily = new FontFamily("Bahnschrift Condensed, Arial Narrow"), Margin = new Thickness(4) };

    /// <summary>Tarjeta de un partido: banderas, equipos, estadio y fecha.</summary>
    public static Border Tarjeta(TicketPremium.Comun.Partido p)
    {
        StackPanel Equipo(string nombre) => new() { Width = 130, Children = {
            new Image { Width = 50, Height = 34, Source = new System.Windows.Media.Imaging.BitmapImage(new Uri(TicketPremium.Comun.Banderas.Url(nombre))) },
            new TextBlock { Text = nombre, Foreground = Claro, FontWeight = FontWeights.Bold, TextAlignment = TextAlignment.Center, TextWrapping = TextWrapping.Wrap } } };
        var vs = Titulo("VS", 20); vs.VerticalAlignment = VerticalAlignment.Center;
        return new Border { Background = Caja, CornerRadius = new CornerRadius(10), Padding = new Thickness(10), Margin = new Thickness(3), Child = new StackPanel { Children = {
            new StackPanel { Orientation = Orientation.Horizontal, HorizontalAlignment = HorizontalAlignment.Center, Children = { Equipo(p.Local), vs, Equipo(p.Visitante) } },
            new TextBlock { Text = $"{p.Grupo} · {p.Estadio} · {p.FechaHora:dd/MM HH:mm}", Foreground = Oro, HorizontalAlignment = HorizontalAlignment.Center, FontSize = 11 } } } };
    }

    /// <summary>Boleto de una entrada comprada, con el mismo diseño de la web.</summary>
    public static Border Boleto(TicketPremium.Comun.Factura f, TicketPremium.Comun.LineaFactura l, TicketPremium.Comun.Partido p)
    {
        TextBlock T(string t, double tam = 13, SolidColorBrush c = null, double arriba = 0) => new() { Text = t, FontSize = tam, Foreground = c ?? Claro, Margin = new Thickness(0, arriba, 0, 0), TextWrapping = TextWrapping.Wrap };
        var suave = Color("#8FA0C2");
        var equipos = new WrapPanel { Margin = new Thickness(0, 10, 0, 4) };
        void Equipo(string nombre)
        {
            equipos.Children.Add(new Image { Width = 26, Height = 18, Margin = new Thickness(0, 0, 5, 0), Source = new System.Windows.Media.Imaging.BitmapImage(new Uri(TicketPremium.Comun.Banderas.Url(nombre))) });
            equipos.Children.Add(new TextBlock { Text = nombre, FontWeight = FontWeights.Bold, FontSize = 15, Foreground = Claro });
        }
        if (p == null) equipos.Children.Add(T(l.Partido, 15));
        else { Equipo(p.Local); equipos.Children.Add(new TextBlock { Text = "VS", Foreground = Oro, FontWeight = FontWeights.Bold, Margin = new Thickness(8, 0, 8, 0) }); Equipo(p.Visitante); }
        var pie = new DockPanel { Margin = new Thickness(0, 10, 0, 0) };
        var precio = T($"${l.Precio:0.00}", 22, Oro); precio.FontWeight = FontWeights.Bold; DockPanel.SetDock(precio, Dock.Right);
        pie.Children.Add(precio);
        pie.Children.Add(new StackPanel { Children = { T($"{f.Fecha:dd/MM/yyyy HH:mm}", 11, suave), T($"{f.FormaPago} · {f.Estado}", 11, f.Estado == "PAGADA" ? Color("#66BB6A") : Color("#F9A825")) } });
        var asiento = T(l.Asiento, 18); asiento.FontWeight = FontWeights.Bold; asiento.FontFamily = new FontFamily("Consolas");
        var caja = new StackPanel { Children = {
            new Border { Background = Color("#26324A"), CornerRadius = new CornerRadius(10), Padding = new Thickness(8, 3, 8, 3), HorizontalAlignment = HorizontalAlignment.Left, Child = T("#" + f.Numero, 11, Oro) },
            equipos, T(p?.Grupo ?? "", 12, suave), T("ASIENTO", 10, suave, 6), asiento, T("OCUPA", 10, suave, 6), T(l.Ocupante), T("LOCALIDAD", 10, suave, 6), T(l.Localidad),
            T("ESTADIO", 10, suave, 6), T(p?.Estadio ?? ""), new Border { Height = 1, Background = Color("#27406F"), Margin = new Thickness(0, 10, 0, 0) }, pie } };
        return new Border { Width = 300, Margin = new Thickness(6), Padding = new Thickness(16), Cursor = System.Windows.Input.Cursors.Hand, CornerRadius = new CornerRadius(12),
            Background = Caja, BorderBrush = Oro, BorderThickness = new Thickness(6, 0, 0, 0), Child = caja };
    }

    /// <summary>Estilos comunes: botones dorados, pestanas oscuras y tablas.</summary>
    public static ResourceDictionary Estilos() => (ResourceDictionary)System.Windows.Markup.XamlReader.Parse("""
<ResourceDictionary xmlns="http://schemas.microsoft.com/winfx/2006/xaml/presentation" xmlns:x="http://schemas.microsoft.com/winfx/2006/xaml">
 <Style TargetType="Button"><Setter Property="Background" Value="#D4AF55"/><Setter Property="Foreground" Value="#10192F"/><Setter Property="FontWeight" Value="Bold"/><Setter Property="Cursor" Value="Hand"/>
  <Setter Property="Template"><Setter.Value><ControlTemplate TargetType="Button"><Border x:Name="b" Background="{TemplateBinding Background}" CornerRadius="6" Padding="{TemplateBinding Padding}"><ContentPresenter HorizontalAlignment="Center" VerticalAlignment="Center"/></Border>
   <ControlTemplate.Triggers><Trigger Property="IsMouseOver" Value="True"><Setter TargetName="b" Property="Opacity" Value="0.85"/></Trigger><Trigger Property="IsEnabled" Value="False"><Setter TargetName="b" Property="Opacity" Value="0.45"/></Trigger></ControlTemplate.Triggers></ControlTemplate></Setter.Value></Setter></Style>
 <Style TargetType="TabControl"><Setter Property="Background" Value="#0A1326"/><Setter Property="BorderBrush" Value="#27406F"/></Style>
 <Style TargetType="TabItem"><Setter Property="Foreground" Value="#E8EDF7"/><Setter Property="Template"><Setter.Value><ControlTemplate TargetType="TabItem"><Border x:Name="b" Background="Transparent" CornerRadius="8,8,0,0" Padding="16,8" Cursor="Hand"><ContentPresenter ContentSource="Header"/></Border>
   <ControlTemplate.Triggers><Trigger Property="IsSelected" Value="True"><Setter TargetName="b" Property="Background" Value="#D4AF55"/><Setter Property="Foreground" Value="#10192F"/></Trigger></ControlTemplate.Triggers></ControlTemplate></Setter.Value></Setter></Style>
 <Style TargetType="DataGrid"><Setter Property="RowBackground" Value="#132546"/><Setter Property="AlternatingRowBackground" Value="#172C52"/><Setter Property="Foreground" Value="#E8EDF7"/><Setter Property="HorizontalGridLinesBrush" Value="#27406F"/><Setter Property="BorderBrush" Value="#27406F"/><Setter Property="Background" Value="#132546"/><Setter Property="GridLinesVisibility" Value="Horizontal"/><Setter Property="HeadersVisibility" Value="Column"/></Style>
 <Style TargetType="DataGridColumnHeader"><Setter Property="Background" Value="#132546"/><Setter Property="Foreground" Value="#D4AF55"/><Setter Property="FontWeight" Value="Bold"/><Setter Property="Padding" Value="8,6"/></Style>
 <Style TargetType="ListBox"><Setter Property="Background" Value="#0A1326"/><Setter Property="BorderBrush" Value="#27406F"/></Style>
</ResourceDictionary>
""");

    public static Button Boton(string texto, Func<Task> accion)
    {
        var b = new Button { Content = texto, Padding = new Thickness(12, 5, 12, 5), Margin = new Thickness(4) };
        b.Click += async (_, _) => { b.IsEnabled = false; try { await accion(); } catch (Exception e) { MessageBox.Show(e.Message, "TicketPremium"); } finally { b.IsEnabled = true; } };
        return b;
    }
    public static TextBlock Texto(string t = "") => new() { Foreground = Claro, Text = t, Margin = new Thickness(4), TextWrapping = TextWrapping.Wrap, VerticalAlignment = VerticalAlignment.Center };
    public static WrapPanel Fila(params UIElement[] hijos) { var p = new WrapPanel(); foreach (var h in hijos) p.Children.Add(h); return p; }

    /// <summary>Apila los controles arriba y deja el ultimo ocupando el resto.</summary>
    public static DockPanel Columna(params UIElement[] hijos)
    {
        var d = new DockPanel { LastChildFill = true };
        for (int i = 0; i < hijos.Length; i++) { if (i < hijos.Length - 1) DockPanel.SetDock(hijos[i], Dock.Top); d.Children.Add(hijos[i]); }
        return d;
    }

    // Un solo entorno y un solo arranque por visor: pedirlo dos veces con entornos distintos cierra la app.
    static Task<CoreWebView2Environment> entorno;
    static readonly System.Runtime.CompilerServices.ConditionalWeakTable<WebView2, Task> arranques = new();

    public static async Task<WebView2> Listo(WebView2 v)
    {
        await arranques.GetValue(v, Arrancar);
        return v;
    }

    static async Task Arrancar(WebView2 v)
    {
            await v.EnsureCoreWebView2Async(await (entorno ??= CoreWebView2Environment.CreateAsync(null, Path.Combine(Path.GetTempPath(), "TicketPremiumWebView2"))));
            // OpenStreetMap rechaza las teselas sin Referer y NavigateToString no lo envia
            v.CoreWebView2.AddWebResourceRequestedFilter("https://tile.openstreetmap.org/*", CoreWebView2WebResourceContext.Image);
            v.CoreWebView2.WebResourceRequested += (_, a) =>
            {
                a.Request.Headers.SetHeader("Referer", "https://ticketpremium.local/");
                a.Request.Headers.SetHeader("User-Agent", "TicketPremium/1.0 (proyecto academico)");
            };
    }
}
