using ec.edu.monster.controladores;
using ec.edu.monster.modelos;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.vistas
{
    /// <summary>
    /// Mapa de agencias. La pagina solo dibuja: las agencias (SQL Server) y las rutas (OSRM) las calcula
    /// el servidor REST y llegan por estos dos puntos JSON, para que el token no salga del servidor web.
    /// </summary>
    public class PaginaAgencias : PaginaProtegida
    {
        public PaginaAgencias(IConfiguration configuracion) : base(configuracion)
        {
        }

        public void OnGet() => MenuActivo = "agencias";

        public async Task<IActionResult> OnGetAgenciasJsonAsync()
        {
            try
            {
                return new JsonResult((await Servicio.ListarAgenciasAsync()).Agencias);
            }
            catch (ExcepcionServicio e)
            {
                return Error(e);
            }
        }

        public async Task<IActionResult> OnGetRutasJsonAsync(string codigo, double latitud, double longitud)
        {
            try
            {
                return new JsonResult((await Servicio.ObtenerRutasAsync(codigo, latitud, longitud)).Rutas);
            }
            catch (ExcepcionServicio e)
            {
                return Error(e);
            }
        }

        private JsonResult Error(ExcepcionServicio e) => new(new { codigo = e.Codigo, mensaje = e.Message })
        {
            StatusCode = e.RequiereLogin ? 401 : 502
        };
    }
}
