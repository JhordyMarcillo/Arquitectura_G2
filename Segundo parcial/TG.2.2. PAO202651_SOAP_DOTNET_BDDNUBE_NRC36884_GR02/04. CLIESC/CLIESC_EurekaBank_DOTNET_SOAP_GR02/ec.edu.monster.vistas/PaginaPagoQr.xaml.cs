using ec.edu.monster.modelos;
using ec.edu.monster.utilidades;
using System.IO;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Media.Imaging;

namespace ec.edu.monster.vistas
{
    /// <summary>Pago a un comercio con codigo QR (el escritorio usa el comercio elegido o el codigo escrito).</summary>
    public partial class PaginaPagoQr : UserControl
    {
        private readonly VentanaPrincipal ventana;
        private DatosComercio? comercio;
        private string codigo = string.Empty;
        private string claveIdempotencia = Guid.NewGuid().ToString();

        public PaginaPagoQr(VentanaPrincipal ventana)
        {
            InitializeComponent();
            this.ventana = ventana;
            Resultado.Esperar("El comprobante aparecera aqui", "Identifique el comercio y registre el pago.");
            Loaded += async (_, _) => await CargarComerciosAsync();
        }

        private async Task CargarComerciosAsync()
        {
            try
            {
                ComboComercios.ItemsSource = (await App.Servicio.ListarComerciosAsync()).Comercios;
            }
            catch (ExcepcionServicio e)
            {
                ventana.ManejarError(e);
            }
        }

        private async void ComboComercios_SelectionChanged(object sender, SelectionChangedEventArgs e)
        {
            if (ComboComercios.SelectedItem is not DatosComercio elegido)
            {
                return;
            }
            try
            {
                byte[] bytes = await App.Servicio.ObtenerImagenQrAsync(elegido.Token);
                BitmapImage imagen = new();
                imagen.BeginInit();
                imagen.CacheOption = BitmapCacheOption.OnLoad;
                imagen.StreamSource = new MemoryStream(bytes);
                imagen.EndInit();
                ImagenQr.Source = imagen;
            }
            catch (ExcepcionServicio ex)
            {
                ventana.ManejarError(ex);
            }
            Fijar(elegido, elegido.Contenido);
            CampoCodigo.Text = elegido.Contenido;
        }

        private async void Identificar_Click(object sender, RoutedEventArgs e)
        {
            try
            {
                DatosComercio encontrado = (await App.Servicio.IdentificarQrAsync(CampoCodigo.Text)).Comercio!;
                Fijar(encontrado, CampoCodigo.Text.Trim());
            }
            catch (ExcepcionServicio ex)
            {
                comercio = null;
                BotonPagar.IsEnabled = false;
                TextoComercio.Text = string.Empty;
                if (ex.RequiereLogin) { ventana.ManejarError(ex); return; }
                ventana.Notificar(ex.Message, esError: true);
            }
        }

        private void Fijar(DatosComercio elegido, string contenido)
        {
            comercio = elegido;
            codigo = contenido;
            TextoComercio.Text = $"Comercio: {elegido.Nombre} · cobra en {elegido.Moneda}";
            BotonPagar.IsEnabled = true;
        }

        private async void Pagar_Click(object sender, RoutedEventArgs e)
        {
            string cuenta = CampoCuenta.Text.Trim();
            if (comercio is null) { ventana.Notificar("Identifique primero un comercio.", esError: true); return; }
            if (cuenta.Length != 8 || !cuenta.All(char.IsDigit)) { ventana.Notificar("La cuenta debe tener 8 digitos.", esError: true); return; }
            if (string.IsNullOrEmpty(CampoClave.Password)) { ventana.Notificar("Ingrese la clave de la cuenta.", esError: true); return; }
            if (!Formato.IntentarLeerImporte(CampoImporte.Text, out decimal importe)) { ventana.Notificar("Ingrese un importe mayor a cero (ej. 25.50).", esError: true); return; }

            BotonPagar.IsEnabled = false;
            try
            {
                RespuestaPago r = await App.Servicio.PagarConQrAsync(codigo, cuenta, CampoClave.Password, importe, claveIdempotencia);
                DatosPago p = r.Pago!;
                List<(string, string, bool)> filas = new()
                {
                    ("Referencia", p.Referencia, false), ("Comercio", p.Comercio, false), ("Cuenta de origen", p.CuentaOrigen, false),
                    ("Importe", Formato.Dinero(p.Moneda, p.Importe), false)
                };
                if (!r.Repetido) filas.Add(("Nuevo saldo", Formato.Dinero(p.Moneda, r.Saldo), true));
                filas.Add(("Fecha", p.Fecha, false));
                Resultado.Mostrar(true, r.Repetido ? "Pago ya procesado" : "Pago aprobado", r.Mensaje, filas.ToArray());
                ventana.Notificar(r.Mensaje);
                CampoImporte.Clear();
                CampoClave.Clear();
                claveIdempotencia = Guid.NewGuid().ToString();
            }
            catch (ExcepcionServicio ex)
            {
                if (ex.RequiereLogin) { ventana.ManejarError(ex); return; }
                Resultado.Mostrar(false, "Pago rechazado", ex.Message, ("Codigo", ex.Codigo, false));
            }
            finally
            {
                BotonPagar.IsEnabled = comercio is not null;
            }
        }
    }
}
