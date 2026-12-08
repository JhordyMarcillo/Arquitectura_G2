package ec.edu.monster.servicios;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import ec.edu.monster.datos.AccesoDB;
import ec.edu.monster.datos.RepositorioCuenta;
import ec.edu.monster.datos.RepositorioMovimiento;
import ec.edu.monster.datos.RepositorioPagoQR;
import ec.edu.monster.modelos.utilidades.CuentaInterna;
import ec.edu.monster.modelos.utilidades.DatosPago;
import ec.edu.monster.modelos.utilidades.ExcepcionNegocio;
import ec.edu.monster.modelos.utilidades.FabricaRespuesta;
import ec.edu.monster.modelos.utilidades.RespuestaComercio;
import ec.edu.monster.modelos.utilidades.RespuestaComercios;
import ec.edu.monster.modelos.utilidades.RespuestaPago;
import ec.edu.monster.modelos.utilidades.RespuestaPagos;
import ec.edu.monster.modelos.utilidades.SolicitudPagoQR;
import ec.edu.monster.modelos.utilidades.enums.CodigoRespuesta;
import ec.edu.monster.modelos.utilidades.enums.EstadoCuenta;
import ec.edu.monster.modelos.utilidades.enums.TipoMovimiento;
import ec.edu.monster.modelos.utilidades.mapeadores.TipoMovimientoMapper;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/** El pago descuenta de la cuenta del cliente (mas el costo) y acredita la del comercio en una transaccion. */
public class ServicioPagosQR {

    private static final BigDecimal MAXIMO = new BigDecimal("10000");
    private static final Pattern UUID_QR = Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

    private final RepositorioPagoQR repositorio = new RepositorioPagoQR();
    private final RepositorioCuenta repositorioCuenta = new RepositorioCuenta();
    private final RepositorioMovimiento repositorioMovimiento = new RepositorioMovimiento();

    public RespuestaComercios listarComercios() throws SQLException {
        RespuestaComercios r = FabricaRespuesta.exito(RespuestaComercios::new, "Comercios consultados correctamente");
        r.comercios = repositorio.listarComercios();
        return r;
    }

    public RespuestaComercio identificar(String codigo) throws SQLException {
        String token = extraerToken(codigo);
        try (Connection conexion = AccesoDB.obtenerConexion()) {
            RespuestaComercio r = FabricaRespuesta.exito(RespuestaComercio::new, "Comercio identificado");
            r.comercio = comercio(conexion, token).comercio();
            return r;
        }
    }

    public byte[] imagenQr(String codigo) throws SQLException {
        String contenido = identificar(codigo).comercio.contenido;
        try {
            BitMatrix matriz = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, 328, 328);
            BufferedImage imagen = new BufferedImage(matriz.getWidth(), matriz.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < matriz.getWidth(); x++) {
                for (int y = 0; y < matriz.getHeight(); y++) {
                    imagen.setRGB(x, y, matriz.get(x, y) ? 0x000000 : 0xFFFFFF);
                }
            }
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            ImageIO.write(imagen, "png", salida);
            return salida.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("No se pudo generar el codigo QR", e);
        }
    }

    public RespuestaPago pagar(SolicitudPagoQR solicitud, String codigoEmpleado) throws SQLException {
        String token = extraerToken(solicitud == null ? null : solicitud.codigo);
        String origen = ServicioOperaciones.requerido(solicitud.cuentaOrigen, "La cuenta de origen es obligatoria");
        String clave = ServicioOperaciones.requerido(solicitud.claveOrigen, "La clave de la cuenta de origen es obligatoria");
        String idem = ServicioOperaciones.requerido(solicitud.claveIdempotencia, "La clave de idempotencia es obligatoria");
        if (idem.length() > 60) {
            throw new ExcepcionNegocio(CodigoRespuesta.DATOS_INCONSISTENTES, "La clave de idempotencia admite maximo 60 caracteres");
        }
        ServicioOperaciones.validarImporte(solicitud.importe);
        BigDecimal importe = solicitud.importe;
        if (importe.compareTo(MAXIMO) > 0) {
            throw new ExcepcionNegocio(CodigoRespuesta.DATOS_INCONSISTENTES, "El pago maximo por operacion es 10000.00");
        }

        try (Connection conexion = AccesoDB.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                // misma clave = solicitud reenviada: se devuelve el pago anterior sin cobrar otra vez
                String existente = repositorio.referenciaPorClave(conexion, idem);
                if (existente != null) {
                    conexion.commit();
                    return respuesta(repositorio.buscarPago(existente), BigDecimal.ZERO, true);
                }
                RepositorioPagoQR.ComercioQr encontrado = comercio(conexion, token);
                String destino = encontrado.comercio().cuenta;
                if (origen.equals(destino)) {
                    throw new ExcepcionNegocio(CodigoRespuesta.MISMA_CUENTA, "La cuenta de origen es la cuenta del comercio");
                }
                // se bloquean en orden de codigo para evitar interbloqueos
                boolean origenPrimero = origen.compareTo(destino) < 0;
                CuentaInterna primera = cuentaActiva(conexion, origenPrimero ? origen : destino);
                CuentaInterna segunda = cuentaActiva(conexion, origenPrimero ? destino : origen);
                CuentaInterna datosOrigen = origenPrimero ? primera : segunda;
                CuentaInterna datosDestino = origenPrimero ? segunda : primera;

                ServicioOperaciones.validarClave(datosOrigen, clave);
                if (!datosOrigen.getCodigoMoneda().equals(datosDestino.getCodigoMoneda())) {
                    throw new ExcepcionNegocio(CodigoRespuesta.MONEDAS_DISTINTAS, "El comercio cobra en " + datosDestino.getMoneda()
                            + " y la cuenta " + origen + " es en " + datosOrigen.getMoneda() + ". Pague con una cuenta en " + datosDestino.getMoneda());
                }
                ServicioOperaciones.validarSaldo(datosOrigen, importe);

                datosOrigen.setSaldo(datosOrigen.getSaldo().subtract(importe).subtract(datosOrigen.getCostoMovimiento()));
                movimiento(conexion, datosOrigen, codigoEmpleado, TipoMovimiento.PAGO_QR_SALIDA, importe, destino);
                movimiento(conexion, datosOrigen, codigoEmpleado, TipoMovimiento.COSTO_MOVIMIENTO, datosOrigen.getCostoMovimiento(), null);
                repositorioCuenta.actualizar(conexion, datosOrigen);

                datosDestino.setSaldo(datosDestino.getSaldo().add(importe));
                movimiento(conexion, datosDestino, codigoEmpleado, TipoMovimiento.PAGO_QR_ENTRADA, importe, origen);
                repositorioCuenta.actualizar(conexion, datosDestino);

                String referencia = "PQR-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                        + "-" + ThreadLocalRandom.current().nextInt(1000, 10000);
                repositorio.insertar(conexion, referencia, encontrado.idQr(), origen, destino, importe, codigoEmpleado, idem);
                conexion.commit();
                return respuesta(repositorio.buscarPago(referencia), datosOrigen.getSaldo(), false);
            } catch (RuntimeException | SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    public RespuestaPagos historial(String cuenta) throws SQLException {
        RespuestaPagos r = FabricaRespuesta.exito(RespuestaPagos::new, "Pagos consultados correctamente");
        r.pagos = repositorio.listar(cuenta);
        return r;
    }

    public RespuestaPago comprobante(String referencia) throws SQLException {
        DatosPago pago = repositorio.buscarPago(referencia == null ? "" : referencia.trim());
        if (pago == null) {
            throw new ExcepcionNegocio(CodigoRespuesta.PAGO_NO_EXISTE, "El pago " + referencia + " no existe");
        }
        return respuesta(pago, BigDecimal.ZERO, false);
    }

    /** Acepta el contenido del QR (EUREKABANK|PAY|token) o el token solo. */
    static String extraerToken(String codigo) {
        String texto = codigo == null ? "" : codigo.trim();
        if (texto.startsWith(RepositorioPagoQR.PREFIJO_QR)) {
            texto = texto.substring(RepositorioPagoQR.PREFIJO_QR.length());
        }
        texto = texto.toLowerCase(Locale.ROOT);
        if (!UUID_QR.matcher(texto).matches()) {
            throw new ExcepcionNegocio(CodigoRespuesta.QR_INVALIDO, "El codigo QR no tiene un formato valido");
        }
        return texto;
    }

    private RepositorioPagoQR.ComercioQr comercio(Connection conexion, String token) throws SQLException {
        RepositorioPagoQR.ComercioQr encontrado = repositorio.buscarPorToken(conexion, token);
        if (encontrado == null) {
            throw new ExcepcionNegocio(CodigoRespuesta.COMERCIO_NO_EXISTE, "El codigo QR no pertenece a ningun comercio activo");
        }
        return encontrado;
    }

    private CuentaInterna cuentaActiva(Connection conexion, String codigo) throws SQLException {
        CuentaInterna cuenta = repositorioCuenta.buscarParaActualizar(conexion, codigo);
        if (cuenta == null) {
            throw new ExcepcionNegocio(CodigoRespuesta.CUENTA_NO_EXISTE, "La cuenta " + codigo + " no existe");
        }
        if (cuenta.getEstado() != EstadoCuenta.ACTIVO) {
            throw new ExcepcionNegocio(CodigoRespuesta.CUENTA_NO_ACTIVA, "La cuenta " + codigo + " no esta activa (" + cuenta.getEstado() + ")");
        }
        return cuenta;
    }

    private void movimiento(Connection conexion, CuentaInterna cuenta, String empleado, TipoMovimiento tipo, BigDecimal importe,
            String referencia) throws SQLException {
        cuenta.setContadorMovimientos(cuenta.getContadorMovimientos() + 1);
        repositorioMovimiento.insertar(conexion, cuenta.getCodigo(), cuenta.getContadorMovimientos(), empleado,
                TipoMovimientoMapper.aCodigo(tipo), importe, referencia);
    }

    private static RespuestaPago respuesta(DatosPago pago, BigDecimal saldo, boolean repetido) {
        RespuestaPago r = FabricaRespuesta.exito(RespuestaPago::new, repetido ? "El pago ya se habia procesado" : "Pago realizado correctamente");
        r.pago = pago;
        r.saldo = saldo.setScale(2, RoundingMode.HALF_UP);
        r.repetido = repetido;
        return r;
    }
}
