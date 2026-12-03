using ec.edu.monster.controladores;
using ec.edu.monster.modelos;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.vistas
{
    /// <summary>Historial de pagos con QR (de todas las cuentas o de una).</summary>
    public class PaginaPagos : PaginaProtegida
    {
        public PaginaPagos(IConfiguration configuracion) : base(configuracion)
        {
        }

        [BindProperty(SupportsGet = true)] public string? Cuenta { get; set; }
        public List<DatosPago> Pagos { get; private set; } = new();

        public async Task<IActionResult> OnGetAsync()
        {
            MenuActivo = "pagos";
            try
            {
                Pagos = (await Servicio.ListarPagosAsync(Cuenta)).Pagos;
            }
            catch (ExcepcionServicio e)
            {
                return ManejarError(e) ?? Page();
            }
            return Page();
        }
    }
}
