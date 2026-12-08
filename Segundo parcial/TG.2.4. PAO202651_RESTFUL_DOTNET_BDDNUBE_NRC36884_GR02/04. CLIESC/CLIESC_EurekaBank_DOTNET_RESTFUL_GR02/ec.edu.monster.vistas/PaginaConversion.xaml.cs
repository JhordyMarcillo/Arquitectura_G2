using ec.edu.monster.modelos;
using ec.edu.monster.utilidades;
using System.Globalization;
using System.Windows;
using System.Windows.Controls;

namespace ec.edu.monster.vistas
{
    /// <summary>Conversion de importes y de saldos de cuentas con la API Frankfurter.</summary>
    public partial class PaginaConversion : UserControl
    {
        private readonly VentanaPrincipal ventana;

        public PaginaConversion(VentanaPrincipal ventana)
        {
            InitializeComponent();
            this.ventana = ventana;
            Resultado.Esperar("El resultado aparecera aqui", "Elija una conversion.");
            Loaded += async (_, _) => await CargarMonedasAsync();
        }

        private async Task CargarMonedasAsync()
        {
            try
            {
                List<string> monedas = (await App.Servicio.ListarMonedasAsync()).Monedas;
                foreach (ComboBox combo in new[] { ComboDe, ComboA, ComboSaldoA })
                {
                    combo.ItemsSource = monedas;
                }
                ComboDe.SelectedItem = "USD";
                ComboA.SelectedItem = "EUR";
                ComboSaldoA.SelectedItem = "USD";
            }
            catch (ExcepcionServicio e)
            {
                ventana.ManejarError(e);
            }
        }

        private async void ConvertirImporte_Click(object sender, RoutedEventArgs e)
        {
            if (!Formato.IntentarLeerImporte(CampoMonto.Text, out decimal monto))
            {
                ventana.Notificar("Ingrese un monto mayor a cero (ej. 150.50).", esError: true);
                return;
            }
            await EjecutarAsync(() => App.Servicio.ConvertirAsync((string)ComboDe.SelectedItem, (string)ComboA.SelectedItem, monto));
        }

        private async void ConvertirSaldo_Click(object sender, RoutedEventArgs e)
        {
            string cuenta = CampoCuenta.Text.Trim();
            if (cuenta.Length != 8 || !cuenta.All(char.IsDigit))
            {
                ventana.Notificar("La cuenta debe tener 8 digitos.", esError: true);
                return;
            }
            await EjecutarAsync(() => App.Servicio.ConvertirSaldoAsync(cuenta, (string)ComboSaldoA.SelectedItem));
        }

        private async Task EjecutarAsync(Func<Task<RespuestaConversion>> accion)
        {
            try
            {
                RespuestaConversion r = await accion();
                CultureInfo c = CultureInfo.InvariantCulture;
                List<(string, string, bool)> filas = new();
                if (r.Cuenta is not null) filas.Add(("Cuenta", r.Cuenta, false));
                filas.Add(("Tasa", $"1 {r.De} = {r.Tasa.ToString("0.#####", c)} {r.A}", false));
                filas.Add(("Fecha de la tasa", r.Fecha, false));
                filas.Add(("Fuente", "api.frankfurter.dev", false));
                Resultado.Mostrar(true, $"{r.Monto.ToString("#,##0.00", c)} {r.De} = {r.Resultado.ToString("#,##0.00", c)} {r.A}", r.Mensaje, filas.ToArray());
            }
            catch (ExcepcionServicio e)
            {
                if (e.RequiereLogin) { ventana.ManejarError(e); return; }
                Resultado.Mostrar(false, "No se pudo convertir", e.Message, ("Codigo", e.Codigo, false));
            }
        }
    }
}
