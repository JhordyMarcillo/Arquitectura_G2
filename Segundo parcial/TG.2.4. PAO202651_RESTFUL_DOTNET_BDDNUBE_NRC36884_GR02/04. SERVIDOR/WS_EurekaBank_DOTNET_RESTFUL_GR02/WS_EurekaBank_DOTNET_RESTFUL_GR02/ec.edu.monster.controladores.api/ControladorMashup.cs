using ec.edu.monster.controladores.manejadores;
using ec.edu.monster.modelos.utilidades;
using ec.edu.monster.seguridad;
using ec.edu.monster.servicios;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controladores.api
{
    /// <summary>Funciones del Mashup: conversion de monedas, pagos con QR y agencias con rutas.</summary>
    [ApiController]
    [Route("api/eurekabank")]
    public class ControladorMashup : ControllerBase
    {
        private readonly ServicioConversion servicioConversion = new();
        private readonly ServicioPagosQR servicioPagos = new();
        private readonly ServicioAgencias servicioAgencias = new();

        // ---------------------------------------------------------------- conversion (Frankfurter)

        [HttpGet("conversion/monedas")]
        public ActionResult<RespuestaMonedas> Monedas() => Ok(servicioConversion.Monedas());

        [HttpGet("conversion/tasa")]
        public ActionResult<RespuestaTasa> Tasa([FromQuery] string? de, [FromQuery] string? a) => Ok(servicioConversion.Tasa(de, a));

        [HttpPost("conversion")]
        public ActionResult<RespuestaConversion> Convertir([FromBody] SolicitudConversion solicitud) => Ok(servicioConversion.Convertir(solicitud));

        [HttpGet("cuentas/{cuenta}/conversion")]
        public ActionResult<RespuestaConversion> ConvertirSaldo(string cuenta, [FromQuery] string? a) => Ok(servicioConversion.ConvertirSaldo(cuenta, a, Sesion.CodigoEmpleado));

        // ---------------------------------------------------------------- pagos con QR

        [HttpGet("comercios")]
        public ActionResult<RespuestaComercios> Comercios() => Ok(servicioPagos.ListarComercios());

        [HttpGet("qr/{codigo}")]
        public ActionResult<RespuestaComercio> IdentificarQr(string codigo) => Ok(servicioPagos.Identificar(codigo));

        [HttpGet("qr/{codigo}/imagen")]
        public IActionResult ImagenQr(string codigo, [FromQuery] int tamano = 8) => File(servicioPagos.ImagenQr(codigo, tamano), "image/png");

        [HttpPost("pagos/qr")]
        public ActionResult<RespuestaPago> PagarConQr([FromBody] SolicitudPagoQR solicitud)
            => Ok(servicioPagos.Pagar(solicitud, Sesion.CodigoEmpleado));

        [HttpGet("pagos")]
        public ActionResult<RespuestaPagos> HistorialPagos([FromQuery] string? cuenta) => Ok(servicioPagos.Historial(cuenta));

        [HttpGet("pagos/{referencia}")]
        public ActionResult<RespuestaPago> Comprobante(string referencia) => Ok(servicioPagos.Comprobante(referencia));

        // ---------------------------------------------------------------- agencias y rutas (OSRM)

        [HttpGet("agencias")]
        public ActionResult<RespuestaAgencias> Agencias() => Ok(servicioAgencias.Listar());

        [HttpGet("agencias/{codigo}/rutas")]
        public ActionResult<RespuestaRutas> Rutas(string codigo, [FromQuery] double latitud, [FromQuery] double longitud)
            => Ok(servicioAgencias.Rutas(codigo, latitud, longitud));

        private SesionEmpleado Sesion => (SesionEmpleado)HttpContext.Items[ManejadorAutenticacion.CLAVE_SESION]!;
    }
}
