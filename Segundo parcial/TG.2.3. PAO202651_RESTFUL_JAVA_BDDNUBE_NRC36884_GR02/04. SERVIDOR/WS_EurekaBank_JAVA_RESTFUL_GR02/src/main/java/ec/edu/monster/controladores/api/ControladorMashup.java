package ec.edu.monster.controladores.api;

import ec.edu.monster.controladores.manejadores.ManejadorAutenticacion;
import ec.edu.monster.modelos.utilidades.ExcepcionNegocio;
import ec.edu.monster.modelos.utilidades.RespuestaAgencias;
import ec.edu.monster.modelos.utilidades.RespuestaComercio;
import ec.edu.monster.modelos.utilidades.RespuestaComercios;
import ec.edu.monster.modelos.utilidades.RespuestaConversion;
import ec.edu.monster.modelos.utilidades.RespuestaMonedas;
import ec.edu.monster.modelos.utilidades.RespuestaPago;
import ec.edu.monster.modelos.utilidades.RespuestaPagos;
import ec.edu.monster.modelos.utilidades.RespuestaRutas;
import ec.edu.monster.modelos.utilidades.RespuestaTasa;
import ec.edu.monster.modelos.utilidades.SolicitudConversion;
import ec.edu.monster.modelos.utilidades.SolicitudPagoQR;
import ec.edu.monster.modelos.utilidades.enums.CodigoRespuesta;
import ec.edu.monster.seguridad.SesionEmpleado;
import ec.edu.monster.servicios.ServicioAgencias;
import ec.edu.monster.servicios.ServicioConversion;
import ec.edu.monster.servicios.ServicioPagosQR;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import java.sql.SQLException;

/** Funciones del Mashup: conversion de monedas, pagos con QR y agencias con rutas. */
@Path("eurekabank")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ControladorMashup {

    private final ServicioConversion conversion = new ServicioConversion();
    private final ServicioPagosQR pagos = new ServicioPagosQR();
    private final ServicioAgencias agencias = new ServicioAgencias();

    @Context
    private ContainerRequestContext peticion;

    @GET
    @Path("conversion/monedas")
    public RespuestaMonedas monedas() {
        return conversion.monedas();
    }

    @GET
    @Path("conversion/tasa")
    public RespuestaTasa tasa(@QueryParam("de") String de, @QueryParam("a") String a) {
        return conversion.tasa(de, a);
    }

    @POST
    @Path("conversion")
    public RespuestaConversion convertir(SolicitudConversion solicitud) {
        return conversion.convertir(solicitud);
    }

    @GET
    @Path("cuentas/{cuenta}/conversion")
    public RespuestaConversion convertirSaldo(@PathParam("cuenta") String cuenta, @QueryParam("a") String a,
            @jakarta.ws.rs.core.Context jakarta.ws.rs.container.ContainerRequestContext peticion) throws SQLException {
        SesionEmpleado sesion = (SesionEmpleado) peticion.getProperty(ManejadorAutenticacion.CLAVE_SESION);
        return conversion.convertirSaldo(cuenta, a, sesion.codigoEmpleado());
    }

    @GET
    @Path("comercios")
    public RespuestaComercios comercios() throws SQLException {
        return pagos.listarComercios();
    }

    @GET
    @Path("qr/{codigo}")
    public RespuestaComercio identificar(@PathParam("codigo") String codigo) throws SQLException {
        return pagos.identificar(codigo);
    }

    @GET
    @Path("qr/{codigo}/imagen")
    @Produces("image/png")
    public byte[] imagenQr(@PathParam("codigo") String codigo) throws SQLException {
        return pagos.imagenQr(codigo);
    }

    @POST
    @Path("pagos/qr")
    public RespuestaPago pagar(SolicitudPagoQR solicitud) throws SQLException {
        SesionEmpleado sesion = (SesionEmpleado) peticion.getProperty(ManejadorAutenticacion.CLAVE_SESION);
        return pagos.pagar(solicitud, sesion.codigoEmpleado());
    }

    @GET
    @Path("pagos")
    public RespuestaPagos historial(@QueryParam("cuenta") String cuenta) throws SQLException {
        return pagos.historial(cuenta);
    }

    @GET
    @Path("pagos/{referencia}")
    public RespuestaPago comprobante(@PathParam("referencia") String referencia) throws SQLException {
        return pagos.comprobante(referencia);
    }

    @GET
    @Path("agencias")
    public RespuestaAgencias listarAgencias() throws SQLException {
        return agencias.listar();
    }

    @GET
    @Path("agencias/{codigo}/rutas")
    public RespuestaRutas rutas(@PathParam("codigo") String codigo, @QueryParam("latitud") String latitud,
            @QueryParam("longitud") String longitud) throws SQLException {
        try {
            return agencias.rutas(codigo, Double.parseDouble(latitud), Double.parseDouble(longitud));
        } catch (NumberFormatException | NullPointerException e) {
            throw new ExcepcionNegocio(CodigoRespuesta.DATOS_INCONSISTENTES, "Las coordenadas de origen no son validas");
        }
    }
}
