package ec.edu.monster.servicios;

import ec.edu.monster.modelos.RespuestaAgencias;
import ec.edu.monster.modelos.RespuestaComercio;
import ec.edu.monster.modelos.RespuestaComercios;
import ec.edu.monster.modelos.RespuestaConversion;
import ec.edu.monster.modelos.RespuestaImagen;
import ec.edu.monster.modelos.RespuestaMonedas;
import ec.edu.monster.modelos.RespuestaPago;
import ec.edu.monster.modelos.RespuestaPagos;
import ec.edu.monster.modelos.RespuestaRutas;
import ec.edu.monster.modelos.RespuestaAutenticacion;
import ec.edu.monster.modelos.RespuestaCuentas;
import ec.edu.monster.modelos.RespuestaMovimientos;
import ec.edu.monster.modelos.RespuestaOperacion;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import java.math.BigDecimal;

/**
 * Contrato SOAP del servicio WSEurekaBank, espejo del publicado por el servidor
 * (espacio de nombres http://ws.monster.edu.ec/, ver CONTRATO_EUREKABANK_GR02.md, seccion 4).
 * Sirve para el servidor Java (TI.1.1) y para el .NET (TI.1.2).
 */
@WebService(name = "WSEurekaBank", targetNamespace = ContratoWSEurekaBank.ESPACIO_NOMBRES)
public interface ContratoWSEurekaBank {

    String ESPACIO_NOMBRES = "http://ws.monster.edu.ec/";
    String ACCION = ESPACIO_NOMBRES + "WSEurekaBank/";

    @WebMethod(operationName = "iniciarSesion", action = ACCION + "iniciarSesion")
    @WebResult(name = "iniciarSesionResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaAutenticacion iniciarSesion(
            @WebParam(name = "usuario", targetNamespace = ESPACIO_NOMBRES) String usuario,
            @WebParam(name = "clave", targetNamespace = ESPACIO_NOMBRES) String clave);

    @WebMethod(operationName = "listarCuentas", action = ACCION + "listarCuentas")
    @WebResult(name = "listarCuentasResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaCuentas listarCuentas(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token);

    @WebMethod(operationName = "consultarMovimientos", action = ACCION + "consultarMovimientos")
    @WebResult(name = "consultarMovimientosResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaMovimientos consultarMovimientos(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "cuenta", targetNamespace = ESPACIO_NOMBRES) String cuenta);

    @WebMethod(operationName = "registrarDeposito", action = ACCION + "registrarDeposito")
    @WebResult(name = "registrarDepositoResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaOperacion registrarDeposito(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "cuenta", targetNamespace = ESPACIO_NOMBRES) String cuenta,
            @WebParam(name = "importe", targetNamespace = ESPACIO_NOMBRES) BigDecimal importe);

    @WebMethod(operationName = "registrarRetiro", action = ACCION + "registrarRetiro")
    @WebResult(name = "registrarRetiroResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaOperacion registrarRetiro(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "cuenta", targetNamespace = ESPACIO_NOMBRES) String cuenta,
            @WebParam(name = "clave", targetNamespace = ESPACIO_NOMBRES) String clave,
            @WebParam(name = "importe", targetNamespace = ESPACIO_NOMBRES) BigDecimal importe);

    @WebMethod(operationName = "registrarTransferencia", action = ACCION + "registrarTransferencia")
    @WebResult(name = "registrarTransferenciaResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaOperacion registrarTransferencia(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "cuentaOrigen", targetNamespace = ESPACIO_NOMBRES) String cuentaOrigen,
            @WebParam(name = "claveOrigen", targetNamespace = ESPACIO_NOMBRES) String claveOrigen,
            @WebParam(name = "cuentaDestino", targetNamespace = ESPACIO_NOMBRES) String cuentaDestino,
            @WebParam(name = "importe", targetNamespace = ESPACIO_NOMBRES) BigDecimal importe);

    @WebMethod(operationName = "listarMonedas", action = ACCION + "listarMonedas")
    @WebResult(name = "listarMonedasResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaMonedas listarMonedas(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token);

    @WebMethod(operationName = "convertir", action = ACCION + "convertir")
    @WebResult(name = "convertirResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaConversion convertir(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "de", targetNamespace = ESPACIO_NOMBRES) String de,
            @WebParam(name = "a", targetNamespace = ESPACIO_NOMBRES) String a,
            @WebParam(name = "monto", targetNamespace = ESPACIO_NOMBRES) BigDecimal monto);

    @WebMethod(operationName = "convertirSaldo", action = ACCION + "convertirSaldo")
    @WebResult(name = "convertirSaldoResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaConversion convertirSaldo(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "cuenta", targetNamespace = ESPACIO_NOMBRES) String cuenta,
            @WebParam(name = "a", targetNamespace = ESPACIO_NOMBRES) String a);

    @WebMethod(operationName = "listarComercios", action = ACCION + "listarComercios")
    @WebResult(name = "listarComerciosResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaComercios listarComercios(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token);

    @WebMethod(operationName = "identificarQr", action = ACCION + "identificarQr")
    @WebResult(name = "identificarQrResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaComercio identificarQr(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "codigo", targetNamespace = ESPACIO_NOMBRES) String codigo);

    @WebMethod(operationName = "pagarConQr", action = ACCION + "pagarConQr")
    @WebResult(name = "pagarConQrResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaPago pagarConQr(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "codigo", targetNamespace = ESPACIO_NOMBRES) String codigo,
            @WebParam(name = "cuentaOrigen", targetNamespace = ESPACIO_NOMBRES) String cuentaOrigen,
            @WebParam(name = "claveOrigen", targetNamespace = ESPACIO_NOMBRES) String claveOrigen,
            @WebParam(name = "importe", targetNamespace = ESPACIO_NOMBRES) BigDecimal importe,
            @WebParam(name = "claveIdempotencia", targetNamespace = ESPACIO_NOMBRES) String claveIdempotencia);

    @WebMethod(operationName = "listarPagos", action = ACCION + "listarPagos")
    @WebResult(name = "listarPagosResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaPagos listarPagos(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "cuenta", targetNamespace = ESPACIO_NOMBRES) String cuenta);

    @WebMethod(operationName = "listarAgencias", action = ACCION + "listarAgencias")
    @WebResult(name = "listarAgenciasResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaAgencias listarAgencias(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token);

    @WebMethod(operationName = "calcularRutas", action = ACCION + "calcularRutas")
    @WebResult(name = "calcularRutasResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaRutas calcularRutas(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "codigoAgencia", targetNamespace = ESPACIO_NOMBRES) String codigoAgencia,
            @WebParam(name = "latitud", targetNamespace = ESPACIO_NOMBRES) double latitud,
            @WebParam(name = "longitud", targetNamespace = ESPACIO_NOMBRES) double longitud);

    @WebMethod(operationName = "obtenerImagenQr", action = ACCION + "obtenerImagenQr")
    @WebResult(name = "obtenerImagenQrResult", targetNamespace = ESPACIO_NOMBRES)
    RespuestaImagen obtenerImagenQr(
            @WebParam(name = "token", targetNamespace = ESPACIO_NOMBRES) String token,
            @WebParam(name = "codigo", targetNamespace = ESPACIO_NOMBRES) String codigo);
}
