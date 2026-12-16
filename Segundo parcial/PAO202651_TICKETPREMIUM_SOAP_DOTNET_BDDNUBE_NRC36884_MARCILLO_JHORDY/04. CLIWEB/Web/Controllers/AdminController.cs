using Microsoft.AspNetCore.Mvc;

/// <summary>MVC de las tablas del catalogo y reporte de ventas (solo ADMIN; el servicio lo verifica).</summary>
public class AdminController : Base
{
    public IActionResult Index() => View(S(x => x.Tablas(Token)));
    public IActionResult Tabla(string id) { ViewBag.Tabla = id; return View(S(x => x.ListarTabla(Token, id))); }

    public IActionResult Editar(string id, string clave)
    {
        var t = S(x => x.ListarTabla(Token, id));
        ViewBag.Tabla = id; ViewBag.Nuevo = clave == null;
        ViewBag.Valores = t.Filas.FirstOrDefault(f => f[0] == clave) ?? t.Columnas.Select(_ => "").ToList();
        return View(t.Columnas);
    }

    [HttpPost, ValidateAntiForgeryToken]
    public IActionResult Guardar(string tabla, List<string> valores, bool nuevo)
    {
        var r = S(x => x.Guardar(Token, tabla, valores.Select(v => v ?? "").ToList(), nuevo));
        TempData["mensaje"] = r.Mensaje;
        return RedirectToAction("Tabla", new { id = tabla });
    }

    [HttpPost, ValidateAntiForgeryToken]
    public IActionResult Eliminar(string tabla, string clave)
    {
        TempData["mensaje"] = S(x => x.Eliminar(Token, tabla, clave)).Mensaje;
        return RedirectToAction("Tabla", new { id = tabla });
    }

    public IActionResult Reporte(string id)
    {
        var partidos = S(x => x.Partidos(Token));
        ViewBag.Partidos = partidos; ViewBag.Partido = partidos.FirstOrDefault(p => p.Codigo == id);
        return View(id == null ? [] : S(x => x.ResumenVentas(Token, id)));
    }
}
