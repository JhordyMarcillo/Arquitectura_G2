using System.Collections.Concurrent;
using CoreWCF;
using TicketPremium.Comun;

static class Sesiones
{
    static readonly ConcurrentDictionary<string, (Sesion s, DateTime vence)> activas = new();
    public static void Crear(Sesion s)
    {
        s.Token = Guid.NewGuid().ToString("N");
        activas[s.Token] = (s, DateTime.UtcNow.AddHours(8));
    }
    public static Sesion Exigir(string token, bool admin = false)
    {
        if (token == null || !activas.TryGetValue(token, out var x) || x.vence < DateTime.UtcNow) throw new FaultException("Sesion no valida. Vuelva a ingresar.");
        if (admin && x.s.Rol != "ADMIN") throw new FaultException("Solo el administrador puede hacer esto.");
        return x.s;
    }
}
