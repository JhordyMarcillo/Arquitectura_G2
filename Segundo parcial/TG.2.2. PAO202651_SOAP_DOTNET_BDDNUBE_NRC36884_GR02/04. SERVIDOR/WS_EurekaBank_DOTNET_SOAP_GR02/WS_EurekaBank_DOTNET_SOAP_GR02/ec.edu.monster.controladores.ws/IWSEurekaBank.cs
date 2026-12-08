using CoreWCF;
using ec.edu.monster.modelos.utilidades;

namespace ec.edu.monster.controladores.ws
{
    /// <summary>Contrato SOAP comun (ver CONTRATO_EUREKABANK_GR02.md, seccion 4).</summary>
    [ServiceContract(Name = "WSEurekaBank", Namespace = EspacioNombres.WS)]
    public interface IWSEurekaBank
    {
        [OperationContract(Name = "iniciarSesion")]
        RespuestaAutenticacion IniciarSesion(string usuario, string clave);

        [OperationContract(Name = "listarCuentas")]
        RespuestaCuentas ListarCuentas(string token);

        [OperationContract(Name = "consultarMovimientos")]
        RespuestaMovimientos ConsultarMovimientos(string token, string cuenta);

        [OperationContract(Name = "registrarDeposito")]
        RespuestaOperacion RegistrarDeposito(string token, string cuenta, decimal importe);

        [OperationContract(Name = "registrarRetiro")]
        RespuestaOperacion RegistrarRetiro(string token, string cuenta, string clave, decimal importe);

        [OperationContract(Name = "registrarTransferencia")]
        RespuestaOperacion RegistrarTransferencia(string token, string cuentaOrigen, string claveOrigen,
                string cuentaDestino, decimal importe);

        // ---- Funciones del Mashup: conversion, pagos con QR y agencias con rutas

        [OperationContract(Name = "listarMonedas")]
        RespuestaMonedas ListarMonedas(string token);

        [OperationContract(Name = "consultarTasa")]
        RespuestaTasa ConsultarTasa(string token, string de, string a);

        [OperationContract(Name = "convertir")]
        RespuestaConversion Convertir(string token, string de, string a, decimal monto);

        [OperationContract(Name = "convertirSaldo")]
        RespuestaConversion ConvertirSaldo(string token, string cuenta, string a);

        [OperationContract(Name = "listarComercios")]
        RespuestaComercios ListarComercios(string token);

        [OperationContract(Name = "identificarQr")]
        RespuestaComercio IdentificarQr(string token, string codigo);

        [OperationContract(Name = "obtenerImagenQr")]
        RespuestaImagen ObtenerImagenQr(string token, string codigo);

        [OperationContract(Name = "pagarConQr")]
        RespuestaPago PagarConQr(string token, string codigo, string cuentaOrigen, string claveOrigen, decimal importe, string claveIdempotencia);

        [OperationContract(Name = "listarPagos")]
        RespuestaPagos ListarPagos(string token, string cuenta);

        [OperationContract(Name = "consultarPago")]
        RespuestaPago ConsultarPago(string token, string referencia);

        [OperationContract(Name = "listarAgencias")]
        RespuestaAgencias ListarAgencias(string token);

        [OperationContract(Name = "calcularRutas")]
        RespuestaRutas CalcularRutas(string token, string codigoAgencia, double latitud, double longitud);
    }
}
