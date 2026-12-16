package ec.edu.monster.controladores.ws;

import ec.edu.monster.controladores.manejadoresws.ManejadorAutenticacion;
import ec.edu.monster.modelos.utilidades.EspacioNombres;
import ec.edu.monster.modelos.utilidades.ExcepcionNegocio;
import ec.edu.monster.modelos.utilidades.FabricaRespuesta;
import ec.edu.monster.modelos.utilidades.IServicioOperaciones;
import ec.edu.monster.modelos.utilidades.Respuesta;
import ec.edu.monster.modelos.utilidades.RespuestaAutenticacion;
import ec.edu.monster.modelos.utilidades.RespuestaCuentas;
import ec.edu.monster.modelos.utilidades.RespuestaMovimientos;
import ec.edu.monster.modelos.utilidades.RespuestaOperacion;
import ec.edu.monster.modelos.utilidades.SolicitudDeposito;
import ec.edu.monster.modelos.utilidades.SolicitudLogin;
import ec.edu.monster.modelos.utilidades.SolicitudRetiro;
import ec.edu.monster.modelos.utilidades.SolicitudTransferencia;
import ec.edu.monster.modelos.utilidades.SolicitudConversion;
import ec.edu.monster.modelos.utilidades.SolicitudPagoQR;
import ec.edu.monster.modelos.utilidades.RespuestaAgencias;
import ec.edu.monster.modelos.utilidades.RespuestaComercio;
import ec.edu.monster.modelos.utilidades.RespuestaComercios;
import ec.edu.monster.modelos.utilidades.RespuestaConversion;
import ec.edu.monster.modelos.utilidades.RespuestaImagen;
import ec.edu.monster.modelos.utilidades.RespuestaMonedas;
import ec.edu.monster.modelos.utilidades.RespuestaPago;
import ec.edu.monster.modelos.utilidades.RespuestaPagos;
import ec.edu.monster.modelos.utilidades.RespuestaRutas;
import ec.edu.monster.modelos.utilidades.RespuestaTasa;
import ec.edu.monster.servicios.ServicioAgencias;
import ec.edu.monster.servicios.ServicioConversion;
import ec.edu.monster.servicios.ServicioPagosQR;
import ec.edu.monster.modelos.utilidades.enums.CodigoRespuesta;
import ec.edu.monster.modelos.utilidades.enums.EstadoToken;
import ec.edu.monster.seguridad.AdministradorTokens;
import ec.edu.monster.seguridad.SesionEmpleado;
import ec.edu.monster.servicios.ServicioAutenticacion;
import ec.edu.monster.servicios.ServicioCuentas;
import ec.edu.monster.servicios.ServicioOperaciones;
import jakarta.annotation.Resource;
import jakarta.jws.HandlerChain;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.xml.ws.WebServiceContext;
import jakarta.xml.ws.handler.MessageContext;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servicio SOAP EurekaBank (document/literal wrapped). Publica las mismas operaciones,
 * nombres y XML que el servicio WCF del TI.1.2 (CONTRATO_EUREKABANK_GR02.md, seccion 4).
 * Los errores de negocio no lanzan fault: vuelven con estado ERROR y su codigo.
 */
@WebService(serviceName = "WSEurekaBank", name = "WSEurekaBank", portName = "WSEurekaBankPort",
        targetNamespace = EspacioNombres.WS)
@HandlerChain(file = "/manejador.xml")
public class WSEurekaBank {

    private static final Logger REGISTRO = Logger.getLogger(WSEurekaBank.class.getName());
    private static final String ACCION = EspacioNombres.WS + "WSEurekaBank/";

    private final ServicioAutenticacion servicioAutenticacion = new ServicioAutenticacion();
    private final ServicioCuentas servicioCuentas = new ServicioCuentas();
    private final ServicioConversion conversion = new ServicioConversion();
    private final ServicioPagosQR pagos = new ServicioPagosQR();
    private final ServicioAgencias agencias = new ServicioAgencias();
    private final IServicioOperaciones servicioOperaciones = new ServicioOperaciones();

    @Resource
    private WebServiceContext contextoWS;

    @FunctionalInterface
    private interface Llamada<T> {
        T ejecutar() throws SQLException;
    }

    @WebMethod(operationName = "iniciarSesion", action = ACCION + "iniciarSesion")
    @WebResult(name = "iniciarSesionResult", targetNamespace = EspacioNombres.WS)
    public RespuestaAutenticacion iniciarSesion(
            @WebParam(name = "usuario", targetNamespace = EspacioNombres.WS) String usuario,
            @WebParam(name = "clave", targetNamespace = EspacioNombres.WS) String clave) {

        return ejecutar(RespuestaAutenticacion::new, () -> {
            SolicitudLogin solicitud = new SolicitudLogin();
            solicitud.setUsuario(usuario);
            solicitud.setClave(clave);
            return servicioAutenticacion.autenticar(solicitud);
        });
    }

    @WebMethod(operationName = "listarCuentas", action = ACCION + "listarCuentas")
    @WebResult(name = "listarCuentasResult", targetNamespace = EspacioNombres.WS)
    public RespuestaCuentas listarCuentas(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token) {

        return ejecutar(RespuestaCuentas::new, () -> {
            validarSesion(token);
            return servicioCuentas.listarCuentas();
        });
    }

    @WebMethod(operationName = "consultarMovimientos", action = ACCION + "consultarMovimientos")
    @WebResult(name = "consultarMovimientosResult", targetNamespace = EspacioNombres.WS)
    public RespuestaMovimientos consultarMovimientos(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "cuenta", targetNamespace = EspacioNombres.WS) String cuenta) {

        return ejecutar(RespuestaMovimientos::new, () -> {
            validarSesion(token);
            return servicioCuentas.consultarMovimientos(cuenta);
        });
    }

    @WebMethod(operationName = "registrarDeposito", action = ACCION + "registrarDeposito")
    @WebResult(name = "registrarDepositoResult", targetNamespace = EspacioNombres.WS)
    public RespuestaOperacion registrarDeposito(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "cuenta", targetNamespace = EspacioNombres.WS) String cuenta,
            @WebParam(name = "importe", targetNamespace = EspacioNombres.WS) BigDecimal importe) {

        return ejecutar(RespuestaOperacion::new, () -> {
            SesionEmpleado sesion = validarSesion(token);
            SolicitudDeposito solicitud = new SolicitudDeposito();
            solicitud.setCuenta(cuenta);
            solicitud.setImporte(importe);
            return servicioOperaciones.depositar(solicitud, sesion.codigoEmpleado());
        });
    }

    @WebMethod(operationName = "registrarRetiro", action = ACCION + "registrarRetiro")
    @WebResult(name = "registrarRetiroResult", targetNamespace = EspacioNombres.WS)
    public RespuestaOperacion registrarRetiro(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "cuenta", targetNamespace = EspacioNombres.WS) String cuenta,
            @WebParam(name = "clave", targetNamespace = EspacioNombres.WS) String clave,
            @WebParam(name = "importe", targetNamespace = EspacioNombres.WS) BigDecimal importe) {

        return ejecutar(RespuestaOperacion::new, () -> {
            SesionEmpleado sesion = validarSesion(token);
            SolicitudRetiro solicitud = new SolicitudRetiro();
            solicitud.setCuenta(cuenta);
            solicitud.setClave(clave);
            solicitud.setImporte(importe);
            return servicioOperaciones.retirar(solicitud, sesion.codigoEmpleado());
        });
    }

    @WebMethod(operationName = "registrarTransferencia", action = ACCION + "registrarTransferencia")
    @WebResult(name = "registrarTransferenciaResult", targetNamespace = EspacioNombres.WS)
    public RespuestaOperacion registrarTransferencia(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "cuentaOrigen", targetNamespace = EspacioNombres.WS) String cuentaOrigen,
            @WebParam(name = "claveOrigen", targetNamespace = EspacioNombres.WS) String claveOrigen,
            @WebParam(name = "cuentaDestino", targetNamespace = EspacioNombres.WS) String cuentaDestino,
            @WebParam(name = "importe", targetNamespace = EspacioNombres.WS) BigDecimal importe) {

        return ejecutar(RespuestaOperacion::new, () -> {
            SesionEmpleado sesion = validarSesion(token);
            SolicitudTransferencia solicitud = new SolicitudTransferencia();
            solicitud.setCuentaOrigen(cuentaOrigen);
            solicitud.setClaveOrigen(claveOrigen);
            solicitud.setCuentaDestino(cuentaDestino);
            solicitud.setImporte(importe);
            return servicioOperaciones.transferir(solicitud, sesion.codigoEmpleado());
        });
    }

    // ------------------------------------------------------------------ funciones del Mashup

    @WebMethod(operationName = "listarMonedas", action = ACCION + "listarMonedas")
    @WebResult(name = "listarMonedasResult", targetNamespace = EspacioNombres.WS)
    public RespuestaMonedas listarMonedas(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token) {

        return ejecutar(RespuestaMonedas::new, () -> {
            validarSesion(token);
            return conversion.monedas();
        });
    }

    @WebMethod(operationName = "consultarTasa", action = ACCION + "consultarTasa")
    @WebResult(name = "consultarTasaResult", targetNamespace = EspacioNombres.WS)
    public RespuestaTasa consultarTasa(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "de", targetNamespace = EspacioNombres.WS) String de,
            @WebParam(name = "a", targetNamespace = EspacioNombres.WS) String a) {

        return ejecutar(RespuestaTasa::new, () -> {
            validarSesion(token);
            return conversion.tasa(de, a);
        });
    }

    @WebMethod(operationName = "convertir", action = ACCION + "convertir")
    @WebResult(name = "convertirResult", targetNamespace = EspacioNombres.WS)
    public RespuestaConversion convertir(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "de", targetNamespace = EspacioNombres.WS) String de,
            @WebParam(name = "a", targetNamespace = EspacioNombres.WS) String a,
            @WebParam(name = "monto", targetNamespace = EspacioNombres.WS) BigDecimal monto) {

        return ejecutar(RespuestaConversion::new, () -> {
            validarSesion(token);
            SolicitudConversion s = new SolicitudConversion();
            s.de = de;
            s.a = a;
            s.monto = monto;
            return conversion.convertir(s);
        });
    }

    @WebMethod(operationName = "convertirSaldo", action = ACCION + "convertirSaldo")
    @WebResult(name = "convertirSaldoResult", targetNamespace = EspacioNombres.WS)
    public RespuestaConversion convertirSaldo(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "cuenta", targetNamespace = EspacioNombres.WS) String cuenta,
            @WebParam(name = "a", targetNamespace = EspacioNombres.WS) String a) {

        return ejecutar(RespuestaConversion::new, () -> {
            SesionEmpleado sesion = validarSesion(token);
            return conversion.convertirSaldo(cuenta, a, sesion.codigoEmpleado());
        });
    }

    @WebMethod(operationName = "listarComercios", action = ACCION + "listarComercios")
    @WebResult(name = "listarComerciosResult", targetNamespace = EspacioNombres.WS)
    public RespuestaComercios listarComercios(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token) {

        return ejecutar(RespuestaComercios::new, () -> {
            validarSesion(token);
            return pagos.listarComercios();
        });
    }

    @WebMethod(operationName = "identificarQr", action = ACCION + "identificarQr")
    @WebResult(name = "identificarQrResult", targetNamespace = EspacioNombres.WS)
    public RespuestaComercio identificarQr(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "codigo", targetNamespace = EspacioNombres.WS) String codigo) {

        return ejecutar(RespuestaComercio::new, () -> {
            validarSesion(token);
            return pagos.identificar(codigo);
        });
    }

    @WebMethod(operationName = "obtenerImagenQr", action = ACCION + "obtenerImagenQr")
    @WebResult(name = "obtenerImagenQrResult", targetNamespace = EspacioNombres.WS)
    public RespuestaImagen obtenerImagenQr(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "codigo", targetNamespace = EspacioNombres.WS) String codigo) {

        return ejecutar(RespuestaImagen::new, () -> {
            validarSesion(token);
            RespuestaImagen r = FabricaRespuesta.exito(RespuestaImagen::new, "Imagen generada");
            r.imagen = pagos.imagenQr(codigo);
            return r;
        });
    }

    @WebMethod(operationName = "pagarConQr", action = ACCION + "pagarConQr")
    @WebResult(name = "pagarConQrResult", targetNamespace = EspacioNombres.WS)
    public RespuestaPago pagarConQr(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "codigo", targetNamespace = EspacioNombres.WS) String codigo,
            @WebParam(name = "cuentaOrigen", targetNamespace = EspacioNombres.WS) String cuentaOrigen,
            @WebParam(name = "claveOrigen", targetNamespace = EspacioNombres.WS) String claveOrigen,
            @WebParam(name = "importe", targetNamespace = EspacioNombres.WS) BigDecimal importe,
            @WebParam(name = "claveIdempotencia", targetNamespace = EspacioNombres.WS) String claveIdempotencia) {

        return ejecutar(RespuestaPago::new, () -> {
            SesionEmpleado sesion = validarSesion(token);
            SolicitudPagoQR s = new SolicitudPagoQR();
            s.codigo = codigo;
            s.cuentaOrigen = cuentaOrigen;
            s.claveOrigen = claveOrigen;
            s.importe = importe;
            s.claveIdempotencia = claveIdempotencia;
            return pagos.pagar(s, sesion.codigoEmpleado());
        });
    }

    @WebMethod(operationName = "listarPagos", action = ACCION + "listarPagos")
    @WebResult(name = "listarPagosResult", targetNamespace = EspacioNombres.WS)
    public RespuestaPagos listarPagos(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "cuenta", targetNamespace = EspacioNombres.WS) String cuenta) {

        return ejecutar(RespuestaPagos::new, () -> {
            validarSesion(token);
            return pagos.historial(cuenta);
        });
    }

    @WebMethod(operationName = "consultarPago", action = ACCION + "consultarPago")
    @WebResult(name = "consultarPagoResult", targetNamespace = EspacioNombres.WS)
    public RespuestaPago consultarPago(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "referencia", targetNamespace = EspacioNombres.WS) String referencia) {

        return ejecutar(RespuestaPago::new, () -> {
            validarSesion(token);
            return pagos.comprobante(referencia);
        });
    }

    @WebMethod(operationName = "listarAgencias", action = ACCION + "listarAgencias")
    @WebResult(name = "listarAgenciasResult", targetNamespace = EspacioNombres.WS)
    public RespuestaAgencias listarAgencias(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token) {

        return ejecutar(RespuestaAgencias::new, () -> {
            validarSesion(token);
            return agencias.listar();
        });
    }

    @WebMethod(operationName = "calcularRutas", action = ACCION + "calcularRutas")
    @WebResult(name = "calcularRutasResult", targetNamespace = EspacioNombres.WS)
    public RespuestaRutas calcularRutas(
            @WebParam(name = "token", targetNamespace = EspacioNombres.WS) String token,
            @WebParam(name = "codigoAgencia", targetNamespace = EspacioNombres.WS) String codigoAgencia,
            @WebParam(name = "latitud", targetNamespace = EspacioNombres.WS) double latitud,
            @WebParam(name = "longitud", targetNamespace = EspacioNombres.WS) double longitud) {

        return ejecutar(RespuestaRutas::new, () -> {
            validarSesion(token);
            return agencias.rutas(codigoAgencia, latitud, longitud);
        });
    }

    // ------------------------------------------------------------------ comun

    /** Ejecuta la operacion y convierte cualquier error en la respuesta {estado, codigo, mensaje}. */
    private static <T extends Respuesta> T ejecutar(Supplier<T> constructor, Llamada<T> llamada) {
        try {
            return llamada.ejecutar();
        } catch (ExcepcionNegocio e) {
            return FabricaRespuesta.error(constructor, e.getCodigo(), e.getMessage());
        } catch (SQLException | IllegalStateException e) {
            REGISTRO.log(Level.SEVERE, "Error de base de datos", e);
            return FabricaRespuesta.error(constructor, CodigoRespuesta.ERROR_SERVIDOR, "No se pudo acceder a la base de datos");
        } catch (RuntimeException e) {
            REGISTRO.log(Level.SEVERE, "Error no controlado", e);
            return FabricaRespuesta.error(constructor, CodigoRespuesta.ERROR_SERVIDOR, "Error interno del servidor");
        }
    }

    /** Usa el estado que dejo ManejadorAutenticacion; si no hay contexto (pruebas), valida aqui. */
    private SesionEmpleado validarSesion(String token) {
        EstadoToken estado = null;
        if (contextoWS != null) {
            MessageContext mensaje = contextoWS.getMessageContext();
            estado = (EstadoToken) mensaje.get(ManejadorAutenticacion.ESTADO_TOKEN);
        }
        if (estado == null) {
            estado = AdministradorTokens.validar(token);
        }

        switch (estado) {
            case EXPIRADO -> throw new ExcepcionNegocio(CodigoRespuesta.SESION_EXPIRADA,
                    "La sesion expiro, inicie sesion nuevamente");
            case INVALIDO -> throw new ExcepcionNegocio(CodigoRespuesta.TOKEN_INVALIDO, "Token invalido o ausente");
            default -> {
            }
        }
        SesionEmpleado sesion = AdministradorTokens.obtenerSesion(token == null ? "" : token.trim());
        if (sesion == null) {
            throw new ExcepcionNegocio(CodigoRespuesta.TOKEN_INVALIDO, "Token invalido o ausente");
        }
        return sesion;
    }
}
