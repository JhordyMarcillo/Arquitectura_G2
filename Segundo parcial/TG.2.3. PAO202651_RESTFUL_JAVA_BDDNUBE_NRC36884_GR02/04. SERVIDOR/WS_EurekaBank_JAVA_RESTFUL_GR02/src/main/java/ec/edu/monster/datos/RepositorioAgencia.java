package ec.edu.monster.datos;

import ec.edu.monster.modelos.utilidades.DatosAgencia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RepositorioAgencia {

    private static final String SQL = """
            SELECT chr_agencodigo, vch_agennombre, vch_agendireccion, vch_agenciudad, vch_agenprovincia,
                   IFNULL(vch_agentelefono, ''), IFNULL(vch_agencorreo, ''), dec_agenlatitud, dec_agenlongitud,
                   IFNULL(vch_agenhorario, ''), IFNULL(vch_agenservicios, '')
            FROM Agencia
            WHERE vch_agenestado = 'ACTIVA'
            """;

    public List<DatosAgencia> listarActivas() throws SQLException {
        try (Connection conexion = AccesoDB.obtenerConexion();
                PreparedStatement s = conexion.prepareStatement(SQL + " ORDER BY chr_agencodigo");
                ResultSet f = s.executeQuery()) {
            List<DatosAgencia> lista = new ArrayList<>();
            while (f.next()) {
                lista.add(leer(f));
            }
            return lista;
        }
    }

    public DatosAgencia buscar(String codigo) throws SQLException {
        try (Connection conexion = AccesoDB.obtenerConexion();
                PreparedStatement s = conexion.prepareStatement(SQL + " AND chr_agencodigo = ?")) {
            s.setString(1, codigo);
            try (ResultSet f = s.executeQuery()) {
                return f.next() ? leer(f) : null;
            }
        }
    }

    private static DatosAgencia leer(ResultSet f) throws SQLException {
        DatosAgencia a = new DatosAgencia();
        a.codigo = f.getString(1);
        a.nombre = f.getString(2);
        a.direccion = f.getString(3);
        a.ciudad = f.getString(4);
        a.provincia = f.getString(5);
        a.telefono = f.getString(6);
        a.correo = f.getString(7);
        a.latitud = f.getDouble(8);
        a.longitud = f.getDouble(9);
        a.horario = f.getString(10);
        a.servicios = f.getString(11);
        return a;
    }
}
