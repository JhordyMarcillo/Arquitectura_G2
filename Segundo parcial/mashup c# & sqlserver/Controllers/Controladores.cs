using System.Security.Claims;
using EurekaBank.Data;
using EurekaBank.Models;
using EurekaBank.Services;
using Microsoft.AspNetCore.Authentication;
using Microsoft.AspNetCore.Authentication.Cookies;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.ModelBinding.Validation;
using Microsoft.EntityFrameworkCore;

namespace EurekaBank.Controllers
{
    /// <summary>Herencia: lo comun de los controladores con sesion.</summary>
    public abstract class ControladorBase(EurekaBankContext bd) : Controller
    {
        protected readonly EurekaBankContext Bd = bd;
        protected long IdCliente => long.Parse(User.FindFirstValue("idCliente")!);
        protected bool EsAdmin => User.IsInRole(Usuario.ADMIN);

        /// <summary>El administrador ve todas las cuentas; el cliente solo las suyas.</summary>
        protected IQueryable<Cuenta> CuentasVisibles() =>
                Bd.Cuentas.AsNoTracking().Include(c => c.Cliente).Where(c => EsAdmin || c.IdCliente == IdCliente);
    }

    [AllowAnonymous]
    public class AccesoController(EurekaBankContext bd) : Controller
    {
        public IActionResult Index(string? returnUrl) => View(model: returnUrl);

        [HttpPost]
        public async Task<IActionResult> Index(string usuario, string clave, string? returnUrl)
        {
            Usuario? u = await bd.Usuarios.Include(x => x.Cliente).SingleOrDefaultAsync(x => x.Username == usuario && x.Activo);
            if (u is null || string.IsNullOrEmpty(clave) || !BCrypt.Net.BCrypt.Verify(clave, u.PasswordHash))
            {
                ViewBag.Error = "Usuario o clave incorrectos";
                return View(model: returnUrl);
            }
            var identidad = new ClaimsIdentity(
            [
                new Claim(ClaimTypes.Name, u.Cliente!.NombreCompleto),
                new Claim(ClaimTypes.Role, u.Rol),
                new Claim("idCliente", u.IdCliente.ToString())
            ], CookieAuthenticationDefaults.AuthenticationScheme);
            await HttpContext.SignInAsync(new ClaimsPrincipal(identidad));
            return Url.IsLocalUrl(returnUrl) ? LocalRedirect(returnUrl) : RedirectToAction("Index", "Home");
        }

        [HttpPost]
        public async Task<IActionResult> Salir()
        {
            await HttpContext.SignOutAsync();
            return RedirectToAction(nameof(Index));
        }

        public IActionResult Denegado() => View();
    }

    public class HomeController(EurekaBankContext bd) : ControladorBase(bd)
    {
        public async Task<IActionResult> Index() => View(await CuentasVisibles().OrderBy(c => c.NumeroCuenta).ToListAsync());

        [AllowAnonymous]
        public IActionResult Error() => View();
    }

    public class CuentasController(EurekaBankContext bd, ServicioBanco banco) : ControladorBase(bd)
    {
        public async Task<IActionResult> Movimientos(long id)
        {
            Cuenta? cuenta = await CuentasVisibles().SingleOrDefaultAsync(c => c.IdCuenta == id);
            if (cuenta is null)
            {
                return NotFound();
            }
            cuenta.Movimientos = await Bd.Movimientos.AsNoTracking().Where(m => m.IdCuenta == id)
                    .OrderByDescending(m => m.IdMovimiento).Take(100).ToListAsync();
            return View(cuenta);
        }

        [HttpPost]
        public async Task<IActionResult> Operar(long id, string tipo, decimal valor, string? descripcion)
        {
            if (!await CuentasVisibles().AnyAsync(c => c.IdCuenta == id))
            {
                return NotFound();
            }
            try
            {
                Movimiento m = await banco.RegistrarAsync(id, tipo, valor, descripcion);
                TempData["Exito"] = $"{m.Tipo} de {m.Valor:0.00} registrado. Saldo: {m.SaldoResultante:0.00}";
            }
            catch (ExcepcionNegocio e)
            {
                TempData["Error"] = e.Message;
            }
            return RedirectToAction(nameof(Movimientos), new { id });
        }
    }

    [Authorize(Roles = Usuario.ADMIN)]
    public class ClientesController(EurekaBankContext bd) : ControladorBase(bd)
    {
        public async Task<IActionResult> Index(string? buscar) => View(await Bd.Clientes.AsNoTracking()
                .Include(c => c.Cuentas).Include(c => c.Usuario)
                .Where(c => buscar == null || c.Identificacion.Contains(buscar) || c.Nombre.Contains(buscar) || c.Apellido.Contains(buscar))
                .OrderBy(c => c.Apellido).ToListAsync());

        public async Task<IActionResult> Editar(long? id)
        {
            Cliente? cliente = id is null ? new Cliente() : await Bd.Clientes.Include(c => c.Usuario).SingleOrDefaultAsync(c => c.IdCliente == id);
            return cliente is null ? NotFound() : View(cliente);
        }

        [HttpPost]
        public async Task<IActionResult> Editar(
                [Bind("IdCliente,Identificacion,Nombre,Apellido,Correo,Telefono")] Cliente datos, string? usuario, string? clave)
        {
            Cliente? cliente = datos.IdCliente == 0 ? new Cliente() : await Bd.Clientes.Include(c => c.Usuario).SingleOrDefaultAsync(c => c.IdCliente == datos.IdCliente);
            if (cliente is null)
            {
                return NotFound();
            }
            if (await Bd.Clientes.AnyAsync(c => c.IdCliente != datos.IdCliente && (c.Identificacion == datos.Identificacion || c.Correo == datos.Correo)))
            {
                ModelState.AddModelError("", "Ya existe un cliente con esa identificacion o correo");
            }
            bool creaUsuario = cliente.Usuario is null && !string.IsNullOrWhiteSpace(usuario);
            if (creaUsuario && ((clave?.Length ?? 0) < 8 || await Bd.Usuarios.AnyAsync(u => u.Username == usuario)))
            {
                ModelState.AddModelError("", "El usuario ya existe o la clave tiene menos de 8 caracteres");
            }
            if (!ModelState.IsValid)
            {
                datos.Usuario = cliente.Usuario;
                return View(datos);
            }

            (cliente.Identificacion, cliente.Nombre, cliente.Apellido, cliente.Correo, cliente.Telefono) =
                    (datos.Identificacion, datos.Nombre, datos.Apellido, datos.Correo, datos.Telefono);
            if (creaUsuario)
            {
                cliente.Usuario = new Usuario { Username = usuario!.Trim(), PasswordHash = BCrypt.Net.BCrypt.HashPassword(clave) };
            }
            if (cliente.IdCliente == 0)
            {
                // un cliente nuevo estrena una cuenta de ahorros en cero
                cliente.Cuentas.Add(new Cuenta { NumeroCuenta = "22" + DateTime.Now.ToString("MMddHHmmssf") });
                Bd.Clientes.Add(cliente);
            }
            await Bd.SaveChangesAsync();
            TempData["Exito"] = "Cliente guardado";
            return RedirectToAction(nameof(Index));
        }
    }

    public class DivisasController(EurekaBankContext bd, ClienteFrankfurter frankfurter) : ControladorBase(bd)
    {
        public async Task<IActionResult> Index(string de = "USD", string a = "EUR", decimal monto = 100)
        {
            ViewBag.De = de;
            ViewBag.A = a;
            ViewBag.Monto = monto;
            ViewBag.Cuentas = await CuentasVisibles().Where(c => c.Saldo > 0).Take(10).ToListAsync();
            try
            {
                return View(await frankfurter.ObtenerTasaAsync(de, a));
            }
            catch (ExcepcionNegocio e)
            {
                ViewBag.Error = e.Message;
                return View(null as RespuestaTasa);
            }
        }
    }

    public class AgenciasController(EurekaBankContext bd, ClienteOsrm osrm, ComparadorAgencias comparador) : ControladorBase(bd)
    {
        private Task<List<Agencia>> Activas() => Bd.Agencias.AsNoTracking().Where(a => a.Activa).OrderBy(a => a.Codigo).ToListAsync();

        public IActionResult Index() => View();

        public async Task<IActionResult> Lista() => Json(await Activas());

        public async Task<IActionResult> Rutas(string codigo, double latitud, double longitud)
        {
            Agencia? agencia = await Bd.Agencias.AsNoTracking().SingleOrDefaultAsync(a => a.Codigo == codigo && a.Activa);
            if (agencia is null || !Valida(latitud, longitud))
            {
                return BadRequest(new { mensaje = "Agencia o ubicacion no valida" });
            }
            try
            {
                return Json(await Task.Run(() => osrm.ObtenerRutas(latitud, longitud, agencia.Latitud, agencia.Longitud)));
            }
            catch (ExcepcionNegocio e)
            {
                return StatusCode(503, new { mensaje = e.Message });
            }
        }

        public async Task<IActionResult> Comparar(double latitud, double longitud)
        {
            if (!Valida(latitud, longitud))
            {
                return BadRequest(new { mensaje = "Ubicacion no valida" });
            }
            try
            {
                return Json(await comparador.CompararAsync(latitud, longitud, await Activas()));
            }
            catch (ExcepcionNegocio e)
            {
                return StatusCode(503, new { mensaje = e.Message });
            }
        }

        private static bool Valida(double latitud, double longitud) => Math.Abs(latitud) <= 90 && Math.Abs(longitud) <= 180;
    }

    public class PagosQRController(EurekaBankContext bd, ServicioPagosQR pagos) : ControladorBase(bd)
    {
        /// <summary>Caja del comercio: genera el QR de un cobro.</summary>
        [Authorize(Roles = Usuario.ADMIN)]
        public async Task<IActionResult> Generar() => View(await Bd.Establecimientos.AsNoTracking().Where(e => e.Activo).ToListAsync());

        [HttpPost, Authorize(Roles = Usuario.ADMIN)]
        public async Task<IActionResult> Generar(int idEstablecimiento, decimal importe)
        {
            try
            {
                SolicitudPagoQR s = await pagos.CrearSolicitudAsync(idEstablecimiento, importe);
                return RedirectToAction(nameof(Codigo), new { id = s.Token });
            }
            catch (ExcepcionNegocio e)
            {
                TempData["Error"] = e.Message;
                return RedirectToAction(nameof(Generar));
            }
        }

        [Authorize(Roles = Usuario.ADMIN)]
        public async Task<IActionResult> Codigo(string id)
        {
            SolicitudPagoQR? s = await pagos.BuscarAsync(id);
            if (s is null)
            {
                return NotFound();
            }
            string direccion = ServicioPagosQR.DireccionParaCelular(Request, Url.Action(nameof(Resolver), new { id })!);
            ViewBag.Direccion = direccion;
            ViewBag.Imagen = ServicioPagosQR.ImagenBase64(direccion);
            return View(s);
        }

        public async Task<IActionResult> Estado(string id)
        {
            SolicitudPagoQR? s = await pagos.BuscarAsync(id);
            return s is null ? NotFound() : Json(new { estado = s.Estado });
        }

        public IActionResult Escanear() => View();

        /// <summary>A esta direccion lleva el QR: muestra el cobro para confirmarlo (aun no paga nada).</summary>
        public async Task<IActionResult> Resolver(string id)
        {
            SolicitudPagoQR? s = await pagos.BuscarAsync(id ?? "");
            if (s is null)
            {
                TempData["Error"] = "El codigo QR no existe";
                return RedirectToAction(nameof(Escanear));
            }
            ViewBag.Cuentas = await Bd.Cuentas.AsNoTracking().Where(c => c.IdCliente == IdCliente && c.Estado == "ACTIVA").ToListAsync();
            ViewBag.Idempotencia = Guid.NewGuid().ToString("N");
            return View(s);
        }

        [HttpPost]
        public async Task<IActionResult> Confirmar(string token, long idCuenta, string idempotencia)
        {
            try
            {
                PagoQR pago = await pagos.PagarAsync(token, idCuenta, IdCliente, idempotencia);
                return RedirectToAction(nameof(Comprobante), new { id = pago.Referencia });
            }
            catch (Exception e) when (e is ExcepcionNegocio or DbUpdateException)
            {
                TempData["Error"] = e is ExcepcionNegocio ? e.Message : "El pago ya estaba en proceso";
                return RedirectToAction(nameof(Resolver), new { id = token });
            }
        }

        private IQueryable<PagoQR> Visibles() => Bd.PagosQR.AsNoTracking()
                .Include(p => p.Solicitud!).ThenInclude(s => s.Establecimiento).Include(p => p.CuentaOrigen)
                .Where(p => EsAdmin || p.CuentaOrigen!.IdCliente == IdCliente);

        public async Task<IActionResult> Comprobante(Guid id)
        {
            PagoQR? pago = await Visibles().SingleOrDefaultAsync(p => p.Referencia == id);
            return pago is null ? NotFound() : View(pago);
        }

        public async Task<IActionResult> Historial() => View(await Visibles().OrderByDescending(p => p.IdPago).ToListAsync());
    }
}
