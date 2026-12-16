package ec.edu.monster.servidor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acceso minimo a MySQL. Cerrar sin confirmar deshace la transaccion. */
final class Bd implements AutoCloseable {
    interface Fila<T> { T leer(ResultSet r) throws SQLException; }
    private final Connection cn;
    private boolean pendiente;

    Bd(String base) {
        try {
            cn = DriverManager.getConnection(Config.valor("DB_URL", "jdbc:mysql://127.0.0.1:3306") + "/" + base,
                Config.valor("DB_USER", "root"), Config.valor("DB_PASSWORD", ""));
        } catch (SQLException e) { throw new Fallo(500, "No hay conexion con la base de datos: " + e.getMessage()); }
    }
    private static Fallo error(SQLException e) { return new Fallo(500, "Error de base de datos: " + e.getMessage()); }
    private static PreparedStatement preparar(PreparedStatement s, Object[] p) throws SQLException {
        for (int i = 0; i < p.length; i++) s.setObject(i + 1, p[i]);
        return s;
    }
    <T> List<T> lista(String sql, Fila<T> f, Object... p) {
        try (PreparedStatement s = preparar(cn.prepareStatement(sql), p); ResultSet r = s.executeQuery()) {
            List<T> l = new ArrayList<>();
            while (r.next()) l.add(f.leer(r));
            return l;
        } catch (SQLException e) { throw error(e); }
    }
    <T> T uno(String sql, Fila<T> f, Object... p) { List<T> l = lista(sql, f, p); return l.isEmpty() ? null : l.get(0); }
    int contar(String sql, Object... p) { return uno(sql, r -> r.getInt(1), p); }
    int ejecutar(String sql, Object... p) {
        try (PreparedStatement s = preparar(cn.prepareStatement(sql), p)) { return s.executeUpdate(); }
        catch (SQLException e) { throw error(e); }
    }
    /** INSERT que devuelve la clave autogenerada. */
    int insertar(String sql, Object... p) {
        try (PreparedStatement s = preparar(cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS), p)) {
            s.executeUpdate();
            try (ResultSet r = s.getGeneratedKeys()) { r.next(); return r.getInt(1); }
        } catch (SQLException e) { throw error(e); }
    }
    void iniciar() { try { cn.setAutoCommit(false); pendiente = true; } catch (SQLException e) { throw error(e); } }
    void confirmar() { try { cn.commit(); pendiente = false; } catch (SQLException e) { throw error(e); } }
    @Override public void close() {
        try { if (pendiente) cn.rollback(); cn.close(); } catch (SQLException ignorada) { }
    }
    /** "2030-06-24 14:00:00" -> "2030-06-24T14:00" */
    static String iso(String f) { return f == null || f.length() <= 10 ? f : f.substring(0, 16).replace(' ', 'T'); }
}
