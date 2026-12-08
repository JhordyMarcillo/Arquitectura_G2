package ec.edu.monster.servicios;

import ec.edu.monster.modelos.ExcepcionServicio;
import ec.edu.monster.modelos.RespuestaAgencias;
import ec.edu.monster.modelos.RespuestaComercio;
import ec.edu.monster.modelos.RespuestaComercios;
import ec.edu.monster.modelos.RespuestaConversion;
import ec.edu.monster.modelos.RespuestaMonedas;
import ec.edu.monster.modelos.RespuestaPago;
import ec.edu.monster.modelos.RespuestaPagos;
import ec.edu.monster.modelos.RespuestaRutas;
import ec.edu.monster.modelos.RespuestaAutenticacion;
import ec.edu.monster.modelos.RespuestaCuentas;
import ec.edu.monster.modelos.RespuestaMovimientos;
import ec.edu.monster.modelos.RespuestaOperacion;
import java.math.BigDecimal;

/** Operaciones del contrato EurekaBank que consumen los clientes (ver CONTRATO_EUREKABANK_GR02.md). */
public interface IServicioEurekaBank {

    String getUrlServidor();

    void setUrlServidor(String url);

    RespuestaAutenticacion getSesion();

    RespuestaAutenticacion iniciarSesion(String usuario, String clave) throws ExcepcionServicio;

    void cerrarSesion();

    /** Retoma una sesion guardada (por ejemplo, en la sesion HTTP del cliente web). */
    void restaurarSesion(RespuestaAutenticacion sesion);

    RespuestaCuentas listarCuentas() throws ExcepcionServicio;

    RespuestaMovimientos consultarMovimientos(String cuenta) throws ExcepcionServicio;

    RespuestaOperacion depositar(String cuenta, BigDecimal importe) throws ExcepcionServicio;

    RespuestaOperacion retirar(String cuenta, String clave, BigDecimal importe) throws ExcepcionServicio;

    RespuestaOperacion transferir(String cuentaOrigen, String claveOrigen, String cuentaDestino, BigDecimal importe)
            throws ExcepcionServicio;

    // ---- Funciones del Mashup: conversion, pagos con QR y agencias con rutas

    RespuestaMonedas listarMonedas() throws ExcepcionServicio;

    RespuestaConversion convertir(String de, String a, BigDecimal monto) throws ExcepcionServicio;

    RespuestaConversion convertirSaldo(String cuenta, String a) throws ExcepcionServicio;

    RespuestaComercios listarComercios() throws ExcepcionServicio;

    RespuestaComercio identificarQr(String codigo) throws ExcepcionServicio;

    RespuestaPago pagarConQr(String codigo, String cuentaOrigen, String claveOrigen, BigDecimal importe, String claveIdempotencia) throws ExcepcionServicio;

    RespuestaPagos listarPagos(String cuenta) throws ExcepcionServicio;

    RespuestaAgencias listarAgencias() throws ExcepcionServicio;

    RespuestaRutas calcularRutas(String codigoAgencia, double latitud, double longitud) throws ExcepcionServicio;

    byte[] imagenQr(String codigo) throws ExcepcionServicio;
}
