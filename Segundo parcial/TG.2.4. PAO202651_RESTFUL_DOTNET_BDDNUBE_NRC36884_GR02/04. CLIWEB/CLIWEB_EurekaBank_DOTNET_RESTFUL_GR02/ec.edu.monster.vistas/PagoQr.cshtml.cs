using ec.edu.monster.controladores;
using ec.edu.monster.modelos;
using ec.edu.monster.utilidades;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.vistas
{
    /// <summary>Pago a un comercio con codigo QR: escaneo con la camara o codigo escrito a mano.</summary>
    public class PaginaPagoQr : PaginaProtegida
    {
        public PaginaPagoQr(IConfiguration configuracion) : base(configuracion)
        {
        }

        [BindProperty(SupportsGet = true)] public string? Codigo { get; set; }
        [BindProperty] public string? Cuenta { get; set; }
        [BindProperty] public string? Clave { get; set; }
        [BindProperty] public string? Importe { get; set; }
        [BindProperty] public string ClaveIdempotencia { get; set; } = Guid.NewGuid().ToString();

        public List<DatosComercio> Comercios { get; private set; } = new();
        public DatosComercio? ComercioElegido { get; private set; }
        public RespuestaPago? Resultado { get; private set; }
        public string? CodigoError { get; private set; }

        public async Task<IActionResult> OnGetAsync()
        {
            MenuActivo = "qr";
            return await CargarAsync() ?? Page();
        }

        /// <summary>Imagen PNG del QR de un comercio (la pagina no puede enviar el token desde una etiqueta img).</summary>
        public async Task<IActionResult> OnGetImagenAsync(string codigo)
        {
            try
            {
                return File(await Servicio.ObtenerImagenQrAsync(codigo), "image/png");
            }
            catch (ExcepcionServicio)
            {
                return NotFound();
            }
        }

        public async Task<IActionResult> OnPostAsync()
        {
            MenuActivo = "qr";
            IActionResult? redireccion = await CargarAsync();
            if (redireccion is not null) return redireccion;
            if (!Formato.IntentarLeerImporte(Importe ?? string.Empty, out decimal importe))
            {
                MensajeError = "Ingrese un importe mayor a cero (ej. 25.50).";
                return Page();
            }
            try
            {
                Resultado = await Servicio.PagarConQrAsync(Codigo ?? string.Empty, Cuenta?.Trim() ?? string.Empty,
                        Clave ?? string.Empty, importe, ClaveIdempotencia);
                Importe = null;
                Clave = null;
                ClaveIdempotencia = Guid.NewGuid().ToString();
            }
            catch (ExcepcionServicio e)
            {
                IActionResult? salida = ManejarError(e);
                if (salida is not null) return salida;
                CodigoError = e.Codigo;
            }
            return Page();
        }

        private async Task<IActionResult?> CargarAsync()
        {
            try
            {
                Comercios = (await Servicio.ListarComerciosAsync()).Comercios;
                if (!string.IsNullOrWhiteSpace(Codigo))
                {
                    try { ComercioElegido = (await Servicio.IdentificarQrAsync(Codigo)).Comercio; }
                    catch (ExcepcionServicio e) when (!e.RequiereLogin) { MensajeError = e.Message; }
                }
            }
            catch (ExcepcionServicio e)
            {
                return ManejarError(e) ?? Page();
            }
            return null;
        }
    }
}
