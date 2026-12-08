package ec.edu.monster.datos;

import ec.edu.monster.modelos.utilidades.DatosComercio;
import ec.edu.monster.modelos.utilidades.DatosPago;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RepositorioPagoQR {

    public static final String PREFIJO_QR = "EUREKABANK|PAY|";

    private static final String SQL_COMERCIOS = """
            SELECT c.chr_comecodigo, c.vch_comenombre, IFNULL(c.vch_comecategoria, ''), c.chr_cuencodigo,
                   m.vch_monedescripcion, q.chr_qrtoken, q.int_qrcodigo
            FROM Comercio c
            JOIN CodigoQR q ON q.chr_comecodigo = c.chr_comecodigo AND q.vch_qrestado = 'ACTIVO'
            JOIN Cuenta cu ON cu.chr_cuencodigo = c.chr_cuencodigo
            JOIN Moneda m ON m.chr_monecodigo = cu.chr_monecodigo
            WHERE c.vch_comeestado = 'ACTIVO'
            """;

    private static final String SQL_PAGOS = """
            SELECT p.vch_pagoreferencia, c.vch_comenombre, p.chr_cuenorigen, p.chr_cuendestino, p.dec_pagoimporte,
                   m.vch_monedescripcion, p.dtt_pagofecha, p.vch_pagoestado
            FROM PagoQR p
            JOIN CodigoQR q ON q.int_qrcodigo = p.int_qrcodigo
            JOIN Comercio c ON c.chr_comecodigo = q.chr_comecodigo
            JOIN Cuenta co ON co.chr_cuencodigo = p.chr_cuenorigen
            JOIN Moneda m ON m.chr_monecodigo = co.chr_monecodigo
            """;

    /** Comercio y el identificador de su codigo QR. */
    public record ComercioQr(DatosComercio comercio, int idQr) {
    }

    public List<DatosComercio> listarComercios() throws SQLException {
        try (Connection conexion = AccesoDB.obtenerConexion();
                PreparedStatement s = conexion.prepareStatement(SQL_COMERCIOS + " ORDER BY c.chr_comecodigo");
                ResultSet f = s.executeQuery()) {
            List<DatosComercio> lista = new ArrayList<>();
            while (f.next()) {
                lista.add(leerComercio(f));
            }
            return lista;
        }
    }

    public ComercioQr buscarPorToken(Connection conexion, String token) throws SQLException {
        try (PreparedStatement s = conexion.prepareStatement(SQL_COMERCIOS + " AND q.chr_qrtoken = ?")) {
            s.setString(1, token);
            try (ResultSet f = s.executeQuery()) {
                return f.next() ? new ComercioQr(leerComercio(f), f.getInt(7)) : null;
            }
        }
    }

    /** Referencia del pago registrado con esa clave de idempotencia, o null. */
    public String referenciaPorClave(Connection conexion, String clave) throws SQLException {
        try (PreparedStatement s = conexion.prepareStatement("SELECT vch_pagoreferencia FROM PagoQR WHERE vch_pagoclaveidem = ?")) {
            s.setString(1, clave);
            try (ResultSet f = s.executeQuery()) {
                return f.next() ? f.getString(1) : null;
            }
        }
    }

    public void insertar(Connection conexion, String referencia, int idQr, String origen, String destino, BigDecimal importe,
            String empleado, String clave) throws SQLException {
        try (PreparedStatement s = conexion.prepareStatement("""
                INSERT INTO PagoQR (vch_pagoreferencia, int_qrcodigo, chr_cuenorigen, chr_cuendestino, dec_pagoimporte,
                                    chr_emplcodigo, dtt_pagofecha, vch_pagoestado, vch_pagoclaveidem)
                VALUES (?, ?, ?, ?, ?, ?, ?, 'APROBADO', ?)
                """)) {
            s.setString(1, referencia);
            s.setInt(2, idQr);
            s.setString(3, origen);
            s.setString(4, destino);
            s.setBigDecimal(5, importe);
            s.setString(6, empleado);
            s.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            s.setString(8, clave);
            s.executeUpdate();
        }
    }

    public DatosPago buscarPago(String referencia) throws SQLException {
        try (Connection conexion = AccesoDB.obtenerConexion();
                PreparedStatement s = conexion.prepareStatement(SQL_PAGOS + " WHERE p.vch_pagoreferencia = ?")) {
            s.setString(1, referencia);
            try (ResultSet f = s.executeQuery()) {
                return f.next() ? leerPago(f) : null;
            }
        }
    }

    public List<DatosPago> listar(String cuenta) throws SQLException {
        boolean filtrar = cuenta != null && !cuenta.isBlank();
        String sql = SQL_PAGOS + (filtrar ? " WHERE p.chr_cuenorigen = ? OR p.chr_cuendestino = ?" : "")
                + " ORDER BY p.dtt_pagofecha DESC, p.int_pagocodigo DESC";
        try (Connection conexion = AccesoDB.obtenerConexion(); PreparedStatement s = conexion.prepareStatement(sql)) {
            if (filtrar) {
                s.setString(1, cuenta.trim());
                s.setString(2, cuenta.trim());
            }
            try (ResultSet f = s.executeQuery()) {
                List<DatosPago> lista = new ArrayList<>();
                while (f.next()) {
                    lista.add(leerPago(f));
                }
                return lista;
            }
        }
    }

    private static DatosComercio leerComercio(ResultSet f) throws SQLException {
        DatosComercio c = new DatosComercio();
        c.codigo = f.getString(1);
        c.nombre = f.getString(2);
        c.categoria = f.getString(3);
        c.cuenta = f.getString(4);
        c.moneda = f.getString(5);
        c.token = f.getString(6).trim();
        c.contenido = PREFIJO_QR + c.token;
        return c;
    }

    private static DatosPago leerPago(ResultSet f) throws SQLException {
        DatosPago p = new DatosPago();
        p.referencia = f.getString(1);
        p.comercio = f.getString(2);
        p.cuentaOrigen = f.getString(3);
        p.cuentaDestino = f.getString(4);
        p.importe = f.getBigDecimal(5);
        p.moneda = f.getString(6);
        p.fecha = f.getTimestamp(7).toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        p.estado = f.getString(8);
        return p;
    }
}
