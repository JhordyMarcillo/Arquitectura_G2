using System.Text.Json;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Filters;
using Microsoft.AspNetCore.Mvc.ViewFeatures;
using TicketPremium.Comun;

/// <summary>Cliente del SOAP de TicketPremium; el token y el carrito viven en la sesion web.</summary>
public abstract class Base : Controller
{
    static readonly string url = Soap.Url(Environment.GetEnvironmentVariable("SERVIDOR"));
    protected R S<R>(Func<ITicketPremium, R> f) => Soap.Llamar(url, f);
    protected string Token => HttpContext.Session.GetString("token");
    protected List<ItemCompra> Carrito
    {
        get => JsonSerializer.Deserialize<List<ItemCompra>>(HttpContext.Session.GetString("carrito") ?? "[]");
        set => HttpContext.Session.SetString("carrito", JsonSerializer.Serialize(value));
    }
    public override void OnActionExecuting(ActionExecutingContext c)
    {
        if (Token == null && c.ActionDescriptor.RouteValues["action"] is not ("Entrar" or "Caja" or "Pagar"))
            c.Result = Redirect("/Home/Entrar");
    }
}

/// <summary>Errores del servicio (sesion vencida, asiento tomado, servidor apagado) como mensaje en pantalla.</summary>
public class Errores(ITempDataDictionaryFactory temp) : IExceptionFilter
{
    public void OnException(ExceptionContext c)
    {
        if (c.Exception is not System.ServiceModel.CommunicationException and not TimeoutException) return;
        var t = temp.GetTempData(c.HttpContext);
        bool sesion = c.Exception.Message.Contains("Sesion no valida");
        if (sesion) c.HttpContext.Session.Clear();
        t["mensaje"] = c.Exception is System.ServiceModel.FaultException ? c.Exception.Message : "No se pudo conectar con el servidor.";
        t.Save();
        c.Result = new RedirectResult(sesion || c.RouteData.Values["action"]?.ToString() == "Entrar" ? "/Home/Entrar" : "/Home/Carrito");
        c.ExceptionHandled = true;
    }
}
