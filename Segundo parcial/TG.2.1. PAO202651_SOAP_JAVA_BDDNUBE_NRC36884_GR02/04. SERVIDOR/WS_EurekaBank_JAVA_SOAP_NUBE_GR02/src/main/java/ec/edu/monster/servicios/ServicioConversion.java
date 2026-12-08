package ec.edu.monster.servicios;

import ec.edu.monster.datos.RepositorioCuenta;
import ec.edu.monster.integracion.ClienteFrankfurter;
import ec.edu.monster.modelos.utilidades.CuentaInterna;
import ec.edu.monster.modelos.utilidades.ExcepcionNegocio;
import ec.edu.monster.modelos.utilidades.FabricaRespuesta;
import ec.edu.monster.modelos.utilidades.RespuestaConversion;
import ec.edu.monster.modelos.utilidades.RespuestaMonedas;
import ec.edu.monster.modelos.utilidades.RespuestaTasa;
import ec.edu.monster.modelos.utilidades.SolicitudConversion;
import ec.edu.monster.modelos.utilidades.enums.CodigoRespuesta;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;

public class ServicioConversion {

    private final ClienteFrankfurter frankfurter;
    private final RepositorioCuenta repositorioCuenta = new RepositorioCuenta();

    public ServicioConversion() {
        this(new ClienteFrankfurter());
    }

    ServicioConversion(ClienteFrankfurter frankfurter) {
        this.frankfurter = frankfurter;
    }

    public RespuestaMonedas monedas() {
        RespuestaMonedas r = FabricaRespuesta.exito(RespuestaMonedas::new, "Monedas disponibles");
        r.monedas = new ArrayList<>(ClienteFrankfurter.MONEDAS);
        return r;
    }

    public RespuestaTasa tasa(String de, String a) {
        RespuestaTasa t = frankfurter.obtenerTasa(de, a);
        RespuestaTasa r = FabricaRespuesta.exito(RespuestaTasa::new, "Tasa consultada correctamente");
        r.de = t.de;
        r.a = t.a;
        r.tasa = t.tasa;
        r.fecha = t.fecha;
        return r;
    }

    public RespuestaConversion convertir(SolicitudConversion solicitud) {
        ServicioOperaciones.validarImporte(solicitud == null ? null : solicitud.monto);
        return calcular(solicitud.de, solicitud.a, solicitud.monto, null);
    }

    /** Convierte el saldo de una cuenta (01 = Soles/PEN, 02 = Dolares/USD). */
    public RespuestaConversion convertirSaldo(String cuenta, String a) throws SQLException {
        CuentaInterna datos = repositorioCuenta.buscar(ServicioOperaciones.requerido(cuenta, "La cuenta es obligatoria"));
        if (datos == null) {
            throw new ExcepcionNegocio(CodigoRespuesta.CUENTA_NO_EXISTE, "La cuenta " + cuenta + " no existe");
        }
        return calcular("01".equals(datos.getCodigoMoneda()) ? "PEN" : "USD", a, datos.getSaldo(), datos.getCodigo());
    }

    private RespuestaConversion calcular(String de, String a, BigDecimal monto, String cuenta) {
        RespuestaTasa tasa = frankfurter.obtenerTasa(de, a);
        RespuestaConversion r = FabricaRespuesta.exito(RespuestaConversion::new, "Conversion realizada correctamente");
        r.de = tasa.de;
        r.a = tasa.a;
        r.monto = monto;
        r.tasa = tasa.tasa;
        r.resultado = monto.multiply(tasa.tasa).setScale(2, RoundingMode.HALF_UP);
        r.fecha = tasa.fecha;
        r.cuenta = cuenta;
        return r;
    }
}
