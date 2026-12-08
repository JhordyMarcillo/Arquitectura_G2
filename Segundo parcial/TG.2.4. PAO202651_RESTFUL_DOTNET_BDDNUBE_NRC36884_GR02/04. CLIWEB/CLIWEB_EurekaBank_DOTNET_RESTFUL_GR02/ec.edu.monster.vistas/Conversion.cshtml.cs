using ec.edu.monster.controladores;
using ec.edu.monster.modelos;
using ec.edu.monster.utilidades;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.vistas
{
    /// <summary>Conversion de importes y de saldos de cuentas con la API Frankfurter.</summary>
    public class PaginaConversion : PaginaProtegida
    {
        public PaginaConversion(IConfiguration configuracion) : base(configuracion)
        {
        }

        [BindProperty] public string De { get; set; } = "USD";
        [BindProperty] public string A { get; set; } = "EUR";
        [BindProperty] public string? Monto { get; set; }
        [BindProperty] public string? Cuenta { get; set; }
        [BindProperty] public string AMoneda { get; set; } = "USD";

        public List<string> Monedas { get; private set; } = new();
        public RespuestaConversion? Resultado { get; private set; }

        public async Task<IActionResult> OnGetAsync()
        {
            MenuActivo = "conversion";
            return await CargarAsync() ?? Page();
        }

        public async Task<IActionResult> OnPostImporteAsync()
        {
            MenuActivo = "conversion";
            IActionResult? redireccion = await CargarAsync();
            if (redireccion is not null) return redireccion;
            if (!Formato.IntentarLeerImporte(Monto ?? string.Empty, out decimal monto))
            {
                MensajeError = "Ingrese un monto mayor a cero (ej. 150.50).";
                return Page();
            }
            try
            {
                Resultado = await Servicio.ConvertirAsync(De, A, monto);
            }
            catch (ExcepcionServicio e)
            {
                return ManejarError(e) ?? Page();
            }
            return Page();
        }

        public async Task<IActionResult> OnPostSaldoAsync()
        {
            MenuActivo = "conversion";
            IActionResult? redireccion = await CargarAsync();
            if (redireccion is not null) return redireccion;
            try
            {
                Resultado = await Servicio.ConvertirSaldoAsync(Cuenta?.Trim() ?? string.Empty, AMoneda);
            }
            catch (ExcepcionServicio e)
            {
                return ManejarError(e) ?? Page();
            }
            return Page();
        }

        private async Task<IActionResult?> CargarAsync()
        {
            try
            {
                Monedas = (await Servicio.ListarMonedasAsync()).Monedas;
            }
            catch (ExcepcionServicio e)
            {
                return ManejarError(e) ?? Page();
            }
            return null;
        }
    }
}
