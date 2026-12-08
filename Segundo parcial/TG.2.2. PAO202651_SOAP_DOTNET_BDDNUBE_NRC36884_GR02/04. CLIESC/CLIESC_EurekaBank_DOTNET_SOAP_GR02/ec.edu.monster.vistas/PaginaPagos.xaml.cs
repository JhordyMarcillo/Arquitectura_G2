using ec.edu.monster.modelos;
using System.Windows;
using System.Windows.Controls;

namespace ec.edu.monster.vistas
{
    /// <summary>Historial de pagos con QR (de todas las cuentas o de una).</summary>
    public partial class PaginaPagos : UserControl
    {
        private readonly VentanaPrincipal ventana;

        public PaginaPagos(VentanaPrincipal ventana)
        {
            InitializeComponent();
            this.ventana = ventana;
            Loaded += async (_, _) => await CargarAsync();
        }

        private async void Consultar_Click(object sender, RoutedEventArgs e) => await CargarAsync();

        private async Task CargarAsync()
        {
            try
            {
                List<DatosPago> pagos = (await App.Servicio.ListarPagosAsync(CampoCuenta.Text)).Pagos;
                Tabla.ItemsSource = pagos;
                TextoVacio.Text = pagos.Count == 0 ? "Todavia no hay pagos con QR." : string.Empty;
            }
            catch (ExcepcionServicio e)
            {
                ventana.ManejarError(e);
            }
        }
    }
}
