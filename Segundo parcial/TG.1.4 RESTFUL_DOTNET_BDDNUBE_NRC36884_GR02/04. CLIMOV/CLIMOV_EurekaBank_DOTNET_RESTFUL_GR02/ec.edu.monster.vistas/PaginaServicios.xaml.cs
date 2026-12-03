using ec.edu.monster.modelos;
using ec.edu.monster.utilidades;
using System.Globalization;

namespace ec.edu.monster.vistas
{
    /// <summary>Conversion de monedas (Frankfurter), pago con QR e historial de pagos.</summary>
    public partial class PaginaServicios : ContentPage
    {
        private List<DatosComercio> comercios = new();
        private DatosComercio? comercio;
        private string codigo = string.Empty;
        private string claveIdempotencia = Guid.NewGuid().ToString();

        public List<LineaComprobante> Detalle { get; private set; } = new();
        public List<LineaComprobante> Pagos { get; private set; } = new();

        public PaginaServicios()
        {
            InitializeComponent();
            BindingContext = this;
            Seleccionar(SegConversion);
        }

        protected override async void OnAppearing()
        {
            base.OnAppearing();
            await CargarCatalogosAsync();
        }

        private async Task CargarCatalogosAsync()
        {
            try
            {
                if (PickerDe.ItemsSource is null)
                {
                    List<string> monedas = (await App.Servicio.ListarMonedasAsync()).Monedas;
                    PickerDe.ItemsSource = monedas;
                    PickerA.ItemsSource = monedas.ToList();
                    PickerSaldoA.ItemsSource = monedas.ToList();
                    PickerDe.SelectedItem = "USD";
                    PickerA.SelectedItem = "EUR";
                    PickerSaldoA.SelectedItem = "USD";
                }
                comercios = (await App.Servicio.ListarComerciosAsync()).Comercios;
                PickerComercios.ItemsSource = comercios.Select(c => $"{c.Nombre} ({c.Moneda})").ToList();
            }
            catch (ExcepcionServicio e)
            {
                if (e.RequiereLogin) { App.VolverAlLogin(e.Message); return; }
                Mostrar(false, "Sin conexion", e.Message, new List<LineaComprobante>());
            }
        }

        private void Segmento_Clicked(object? sender, EventArgs e) => Seleccionar((Button)sender!);

        private void Seleccionar(Button elegido)
        {
            foreach (Button b in new[] { SegConversion, SegQr, SegPagos })
            {
                bool activo = b == elegido;
                b.BackgroundColor = activo ? Colors.White : Colors.Transparent;
                b.TextColor = activo ? Color.FromArgb("#1D4ED8") : Color.FromArgb("#64748B");
            }
            PanelConversion.IsVisible = elegido == SegConversion;
            PanelQr.IsVisible = elegido == SegQr;
            PanelPagos.IsVisible = elegido == SegPagos;
            PanelComprobante.IsVisible = false;
        }

        // ------------------------------------------------------------------ conversion

        private async void ConvertirImporte_Clicked(object? sender, EventArgs e)
        {
            if (!Formato.IntentarLeerImporte(CampoMonto.Text ?? string.Empty, out decimal monto))
            {
                Mostrar(false, "Revise los datos", "Ingrese un monto mayor a cero (ej. 150.50).", new List<LineaComprobante>());
                return;
            }
            await ConvertirAsync(() => App.Servicio.ConvertirAsync((string)PickerDe.SelectedItem, (string)PickerA.SelectedItem, monto));
        }

        private async void ConvertirSaldo_Clicked(object? sender, EventArgs e)
        {
            string cuenta = CampoCuentaConv.Text?.Trim() ?? string.Empty;
            if (cuenta.Length != 8 || !cuenta.All(char.IsDigit))
            {
                Mostrar(false, "Revise los datos", "La cuenta debe tener 8 digitos.", new List<LineaComprobante>());
                return;
            }
            await ConvertirAsync(() => App.Servicio.ConvertirSaldoAsync(cuenta, (string)PickerSaldoA.SelectedItem));
        }

        private async Task ConvertirAsync(Func<Task<RespuestaConversion>> accion)
        {
            try
            {
                RespuestaConversion r = await accion();
                CultureInfo c = CultureInfo.InvariantCulture;
                List<LineaComprobante> lineas = new();
                if (r.Cuenta is not null) lineas.Add(new() { Etiqueta = "Cuenta", Valor = r.Cuenta });
                lineas.Add(new() { Etiqueta = "Tasa", Valor = $"1 {r.De} = {r.Tasa.ToString("0.#####", c)} {r.A}" });
                lineas.Add(new() { Etiqueta = "Fecha de la tasa", Valor = r.Fecha });
                lineas.Add(new() { Etiqueta = "Fuente", Valor = "Frankfurter" });
                Mostrar(true, $"{r.Monto.ToString("#,##0.00", c)} {r.De} = {r.Resultado.ToString("#,##0.00", c)} {r.A}", r.Mensaje, lineas);
            }
            catch (ExcepcionServicio ex)
            {
                ManejarError(ex);
            }
        }

        // ------------------------------------------------------------------ pago con QR

        private async void PickerComercios_SelectedIndexChanged(object? sender, EventArgs e)
        {
            int i = PickerComercios.SelectedIndex;
            if (i < 0 || i >= comercios.Count) return;
            DatosComercio elegido = comercios[i];
            try
            {
                byte[] bytes = await App.Servicio.ObtenerImagenQrAsync(elegido.Token);
                ImagenQr.Source = ImageSource.FromStream(() => new MemoryStream(bytes));
            }
            catch (ExcepcionServicio ex)
            {
                ManejarError(ex);
            }
            Fijar(elegido, elegido.Contenido);
            CampoCodigo.Text = elegido.Contenido;
        }

        private async void Identificar_Clicked(object? sender, EventArgs e)
        {
            try
            {
                DatosComercio encontrado = (await App.Servicio.IdentificarQrAsync(CampoCodigo.Text ?? string.Empty)).Comercio!;
                Fijar(encontrado, CampoCodigo.Text!.Trim());
            }
            catch (ExcepcionServicio ex)
            {
                comercio = null;
                BotonPagar.IsEnabled = false;
                TextoComercio.Text = string.Empty;
                ManejarError(ex);
            }
        }

        private void Fijar(DatosComercio elegido, string contenido)
        {
            comercio = elegido;
            codigo = contenido;
            TextoComercio.Text = $"Comercio: {elegido.Nombre} · cobra en {elegido.Moneda}";
            BotonPagar.IsEnabled = true;
        }

        private async void Pagar_Clicked(object? sender, EventArgs e)
        {
            string cuenta = CampoCuentaQr.Text?.Trim() ?? string.Empty;
            decimal importe = 0;
            string? error = comercio is null ? "Identifique primero un comercio."
                    : cuenta.Length != 8 || !cuenta.All(char.IsDigit) ? "La cuenta debe tener 8 digitos."
                    : string.IsNullOrEmpty(CampoClaveQr.Text) ? "Ingrese la clave de la cuenta."
                    : !Formato.IntentarLeerImporte(CampoImporteQr.Text ?? string.Empty, out importe) ? "Ingrese un importe mayor a cero (ej. 25.50)."
                    : null;
            if (error is not null)
            {
                Mostrar(false, "Revise los datos", error, new List<LineaComprobante>());
                return;
            }

            BotonPagar.IsEnabled = false;
            try
            {
                RespuestaPago r = await App.Servicio.PagarConQrAsync(codigo, cuenta, CampoClaveQr.Text!, importe, claveIdempotencia);
                DatosPago p = r.Pago!;
                List<LineaComprobante> lineas = new()
                {
                    new() { Etiqueta = "Referencia", Valor = p.Referencia }, new() { Etiqueta = "Comercio", Valor = p.Comercio },
                    new() { Etiqueta = "Cuenta de origen", Valor = p.CuentaOrigen }, new() { Etiqueta = "Importe", Valor = Formato.Dinero(p.Moneda, p.Importe) }
                };
                if (!r.Repetido) lineas.Add(new() { Etiqueta = "Nuevo saldo", Valor = Formato.Dinero(p.Moneda, r.Saldo), Destacado = true });
                lineas.Add(new() { Etiqueta = "Fecha", Valor = p.Fecha });
                Mostrar(true, r.Repetido ? "Pago ya procesado" : "Pago aprobado", r.Mensaje, lineas);
                CampoImporteQr.Text = string.Empty;
                CampoClaveQr.Text = string.Empty;
                claveIdempotencia = Guid.NewGuid().ToString();
            }
            catch (ExcepcionServicio ex)
            {
                ManejarError(ex, "Pago rechazado");
            }
            finally
            {
                BotonPagar.IsEnabled = comercio is not null;
            }
        }

        // ------------------------------------------------------------------ historial

        private async void ConsultarPagos_Clicked(object? sender, EventArgs e)
        {
            try
            {
                List<DatosPago> pagos = (await App.Servicio.ListarPagosAsync(CampoCuentaPagos.Text)).Pagos;
                Pagos = pagos.SelectMany(p => new[]
                {
                    new LineaComprobante { Etiqueta = $"{p.Fecha} · {p.Comercio}", Valor = Formato.Dinero(p.Moneda, p.Importe) },
                    new LineaComprobante { Etiqueta = $"   {p.Referencia} · cuenta {p.CuentaOrigen}", Valor = p.Estado }
                }).ToList();
                OnPropertyChanged(nameof(Pagos));
                TextoPagosVacio.Text = pagos.Count == 0 ? "Todavia no hay pagos con QR." : $"{pagos.Count} pago(s)";
            }
            catch (ExcepcionServicio ex)
            {
                ManejarError(ex);
            }
        }

        // ------------------------------------------------------------------ comprobante

        private void ManejarError(ExcepcionServicio ex, string titulo = "No se pudo completar")
        {
            if (ex.RequiereLogin) { App.VolverAlLogin(ex.Message); return; }
            Mostrar(false, titulo, ex.Message, new List<LineaComprobante> { new() { Etiqueta = "Codigo", Valor = ex.Codigo } });
        }

        private async void Mostrar(bool exito, string titulo, string mensaje, List<LineaComprobante> lineas)
        {
            IconoResultado.Source = exito ? "icono_exito.png" : "icono_error.png";
            TextoResultado.Text = titulo;
            TextoMensaje.Text = mensaje;
            Detalle = lineas;
            OnPropertyChanged(nameof(Detalle));
            PanelComprobante.IsVisible = true;
            if (Content is ScrollView desplazamiento)
            {
                await Task.Delay(100);
                await desplazamiento.ScrollToAsync(0, desplazamiento.ContentSize.Height, true);
            }
        }
    }
}
