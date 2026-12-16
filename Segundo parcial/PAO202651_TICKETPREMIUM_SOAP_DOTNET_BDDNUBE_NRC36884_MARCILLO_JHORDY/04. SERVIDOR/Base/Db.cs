using Microsoft.Data.SqlClient;
using TicketPremium.Comun;

/// <summary>Acceso minimo a SQL Server: parametros @p0, @p1... y transaccion opcional.</summary>
public sealed class Db : IDisposable
{
    readonly SqlConnection cn;
    SqlTransaction tx;
    public Db(string variable) { cn = new SqlConnection(Entorno.Valor(variable)); cn.Open(); }
    public void Iniciar() => tx = cn.BeginTransaction();
    public void Confirmar() { tx.Commit(); tx = null; }
    SqlCommand Cmd(string sql, object[] p)
    {
        var c = new SqlCommand(sql, cn, tx);
        for (int i = 0; i < p.Length; i++) c.Parameters.AddWithValue("@p" + i, p[i] ?? DBNull.Value);
        return c;
    }
    public List<T> Lista<T>(string sql, Func<SqlDataReader, T> fila, params object[] p)
    {
        using var c = Cmd(sql, p);
        using var r = c.ExecuteReader();
        var l = new List<T>();
        while (r.Read()) l.Add(fila(r));
        return l;
    }
    public int Ejecutar(string sql, params object[] p) { using var c = Cmd(sql, p); return c.ExecuteNonQuery(); }
    public object Valor(string sql, params object[] p) { using var c = Cmd(sql, p); var v = c.ExecuteScalar(); return v is DBNull ? null : v; }
    public void Dispose() { tx?.Dispose(); cn.Dispose(); }
}
