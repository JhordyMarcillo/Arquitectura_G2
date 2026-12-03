using System.Windows;
using System.Windows.Controls;
using System.Windows.Media;

namespace ec.edu.monster.vistas
{
    /// <summary>Tarjeta de comprobante reutilizable: estado de espera, exito o error con una lista de datos.</summary>
    public partial class PanelResultado : UserControl
    {
        public PanelResultado()
        {
            InitializeComponent();
        }

        public void Esperar(string titulo, string detalle)
        {
            TextoEsperaTitulo.Text = titulo;
            TextoEsperaDetalle.Text = detalle;
            PanelEspera.Visibility = Visibility.Visible;
            PanelComprobante.Visibility = Visibility.Collapsed;
        }

        public void Mostrar(bool exito, string titulo, string mensaje, params (string Etiqueta, string Valor, bool Destacado)[] detalle)
        {
            PanelEspera.Visibility = Visibility.Collapsed;
            PanelComprobante.Visibility = Visibility.Visible;
            Circulo.Background = (Brush)FindResource(exito ? "Verde" : "Rojo");
            Icono.Text = exito ? "" : "";
            TextoTitulo.Text = titulo;
            TextoMensaje.Text = mensaje;
            Tabla.Children.Clear();
            Tabla.RowDefinitions.Clear();
            foreach ((string etiqueta, string valor, bool destacado) in detalle)
            {
                int fila = Tabla.RowDefinitions.Count;
                Tabla.RowDefinitions.Add(new RowDefinition { Height = GridLength.Auto });
                TextBlock e = new() { Text = etiqueta, Foreground = (Brush)FindResource("TextoSecundario"), Margin = new Thickness(0, 6, 0, 6) };
                TextBlock v = new()
                {
                    Text = valor, FontWeight = FontWeights.SemiBold, FontSize = destacado ? 18 : 13, TextWrapping = TextWrapping.Wrap,
                    Foreground = (Brush)FindResource(destacado ? "Primario" : "Texto"), Margin = new Thickness(12, 6, 0, 6)
                };
                Grid.SetRow(e, fila);
                Grid.SetRow(v, fila);
                Grid.SetColumn(v, 1);
                Tabla.Children.Add(e);
                Tabla.Children.Add(v);
            }
        }
    }
}
