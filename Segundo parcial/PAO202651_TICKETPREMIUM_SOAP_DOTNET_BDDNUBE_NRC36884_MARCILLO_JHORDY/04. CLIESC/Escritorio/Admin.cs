using System.Windows;
using System.Windows.Controls;
using TicketPremium.Comun;

partial class Ventana
{
    async Task<UIElement> PanelAdmin()
    {
        var tablas = new ComboBox { ItemsSource = await S(x => x.Tablas(s.Token)), Width = 160, Margin = new Thickness(4) };
        var grid = new DataGrid { AutoGenerateColumns = false, IsReadOnly = true, Height = 300, SelectionMode = DataGridSelectionMode.Single };
        var formulario = new WrapPanel();
        var campos = new List<TextBox>();
        bool nuevo = true;
        string tabla = null;

        async Task Cargar()
        {
            tabla = (string)tablas.SelectedItem; if (tabla == null) return;
            var nombre = tabla;
            var t = await S(x => x.ListarTabla(s.Token, nombre));
            grid.Columns.Clear(); formulario.Children.Clear(); campos.Clear(); nuevo = true;
            for (int i = 0; i < t.Columnas.Count; i++)
            {
                grid.Columns.Add(new DataGridTextColumn { Header = t.Columnas[i], Binding = new System.Windows.Data.Binding($"[{i}]") });
                var caja = new TextBox { Width = 170, Margin = new Thickness(2) };
                campos.Add(caja);
                formulario.Children.Add(new StackPanel { Children = { Ui.Texto(t.Columnas[i]), caja } });
            }
            grid.ItemsSource = t.Filas;
        }
        tablas.SelectionChanged += async (_, _) => { try { await Cargar(); } catch (Exception e) { MessageBox.Show(e.Message); } };
        grid.SelectionChanged += (_, _) =>
        {
            if (grid.SelectedItem is not List<string> fila) return;
            nuevo = false;
            for (int i = 0; i < campos.Count; i++) campos[i].Text = fila[i];
            campos[0].IsReadOnly = true;
        };
        return new ScrollViewer { Content = new StackPanel { Children = {
            Ui.Fila(Ui.Texto("Tabla"), tablas), grid, formulario,
            Ui.Fila(
                Ui.Boton("Nuevo", () => { nuevo = true; grid.SelectedItem = null; foreach (var c in campos) { c.Text = ""; c.IsReadOnly = false; } return Task.CompletedTask; }),
                Ui.Boton("Guardar", async () => { if (tabla == null) return; var n = tabla; var v = campos.Select(c => c.Text).ToList(); var es = nuevo;
                    var r = await S(x => x.Guardar(s.Token, n, v, es)); MessageBox.Show(r.Mensaje); if (r.Ok) await Cargar(); }),
                Ui.Boton("Eliminar", async () => { if (tabla == null || nuevo || MessageBox.Show("¿Eliminar el registro?", "Confirmar", MessageBoxButton.YesNo) != MessageBoxResult.Yes) return;
                    var n = tabla; var k = campos[0].Text; var r = await S(x => x.Eliminar(s.Token, n, k)); MessageBox.Show(r.Mensaje); if (r.Ok) await Cargar(); })) } } };
    }

    UIElement PanelReporte(List<Partido> partidos)
    {
        var lista = new ComboBox { ItemsSource = partidos, Width = 560, Margin = new Thickness(4) };
        var titulo = Ui.Texto();
        var grid = new DataGrid { IsReadOnly = true };
        return Ui.Columna(Ui.Fila(lista, Ui.Boton("Generar", async () =>
        {
            if (lista.SelectedItem is not Partido p) return;
            grid.ItemsSource = await S(x => x.ResumenVentas(s.Token, p.Codigo));
            titulo.Text = $"Partido: {p.Local} vs {p.Visitante}\nFecha: {p.FechaHora:dd/MM/yyyy}";
        })), titulo, grid);
    }
}
