namespace TicketPremium.Comun;

public static class Carritos
{
    /// <summary>Quita del carrito lo que ya no esta libre (comprado antes por este u otro usuario).</summary>
    public static int Depurar(List<ItemCompra> carrito, Func<string, List<Asiento>> asientos)
    {
        var libres = carrito.Select(i => i.PartidoCodigo).Distinct().ToList()
            .SelectMany(p => asientos(p).Where(a => a.Estado == "LIBRE").Select(a => a.Codigo)).ToHashSet();
        return carrito.RemoveAll(i => !libres.Contains(i.AsientoCodigo));
    }
}
