using CoreWCF;
using ec.edu.monster.controladores.manejadoresws;
using ec.edu.monster.modelos.utilidades;
using ec.edu.monster.servicios;

namespace ec.edu.monster.controladores.ws
{
    /// <summary>
    /// Servicio SOAP EurekaBank. Valida el token y delega en los mismos servicios de negocio
    /// del servidor REST; los errores se devuelven en la respuesta (estado ERROR), no como fault.
    /// </summary>
    [ServiceBehavior(Namespace = EspacioNombres.WS, InstanceContextMode = InstanceContextMode.PerCall)]
    public class WSEurekaBank : IWSEurekaBank
    {
        private readonly ServicioAutenticacion servicioAutenticacion = new();
        private readonly ServicioCuentas servicioCuentas = new();
        private readonly ServicioConversion conversion = new();
        private readonly ServicioPagosQR pagos = new();
        private readonly ServicioAgencias agencias = new();
        private readonly IServicioOperaciones servicioOperaciones = new ServicioOperaciones();

        public RespuestaAutenticacion IniciarSesion(string usuario, string clave) =>
                ManejadorSoap.Ejecutar<RespuestaAutenticacion>(null, _ =>
                        servicioAutenticacion.Autenticar(new SolicitudLogin { Usuario = usuario, Clave = clave }), exigeToken: false);

        public RespuestaCuentas ListarCuentas(string token) =>
                ManejadorSoap.Ejecutar<RespuestaCuentas>(token, _ => servicioCuentas.ListarCuentas());

        public RespuestaMovimientos ConsultarMovimientos(string token, string cuenta) =>
                ManejadorSoap.Ejecutar<RespuestaMovimientos>(token, _ => servicioCuentas.ConsultarMovimientos(cuenta));

        public RespuestaOperacion RegistrarDeposito(string token, string cuenta, decimal importe) =>
                ManejadorSoap.Ejecutar<RespuestaOperacion>(token, sesion =>
                        servicioOperaciones.Depositar(new SolicitudDeposito { Cuenta = cuenta, Importe = importe },
                                sesion!.CodigoEmpleado));

        public RespuestaOperacion RegistrarRetiro(string token, string cuenta, string clave, decimal importe) =>
                ManejadorSoap.Ejecutar<RespuestaOperacion>(token, sesion =>
                        servicioOperaciones.Retirar(new SolicitudRetiro { Cuenta = cuenta, Clave = clave, Importe = importe },
                                sesion!.CodigoEmpleado));

        public RespuestaOperacion RegistrarTransferencia(string token, string cuentaOrigen, string claveOrigen,
                string cuentaDestino, decimal importe) =>
                ManejadorSoap.Ejecutar<RespuestaOperacion>(token, sesion =>
                        servicioOperaciones.Transferir(new SolicitudTransferencia
                        {
                            CuentaOrigen = cuentaOrigen,
                            ClaveOrigen = claveOrigen,
                            CuentaDestino = cuentaDestino,
                            Importe = importe
                        }, sesion!.CodigoEmpleado));

        // ---------------------------------------------------------------- funciones del Mashup

        public RespuestaMonedas ListarMonedas(string token) =>
                ManejadorSoap.Ejecutar<RespuestaMonedas>(token, sesion => conversion.Monedas());

        public RespuestaTasa ConsultarTasa(string token, string de, string a) =>
                ManejadorSoap.Ejecutar<RespuestaTasa>(token, sesion => conversion.Tasa(de, a));

        public RespuestaConversion Convertir(string token, string de, string a, decimal monto) =>
                ManejadorSoap.Ejecutar<RespuestaConversion>(token, sesion => conversion.Convertir(new SolicitudConversion { De = de, A = a, Monto = monto }));

        public RespuestaConversion ConvertirSaldo(string token, string cuenta, string a) =>
                ManejadorSoap.Ejecutar<RespuestaConversion>(token, sesion => conversion.ConvertirSaldo(cuenta ?? string.Empty, a, sesion!.CodigoEmpleado));

        public RespuestaComercios ListarComercios(string token) =>
                ManejadorSoap.Ejecutar<RespuestaComercios>(token, sesion => pagos.ListarComercios());

        public RespuestaComercio IdentificarQr(string token, string codigo) =>
                ManejadorSoap.Ejecutar<RespuestaComercio>(token, sesion => pagos.Identificar(codigo));

        public RespuestaImagen ObtenerImagenQr(string token, string codigo) =>
                ManejadorSoap.Ejecutar<RespuestaImagen>(token, sesion => ImagenQr(codigo));

        public RespuestaPago PagarConQr(string token, string codigo, string cuentaOrigen, string claveOrigen, decimal importe, string claveIdempotencia) =>
                ManejadorSoap.Ejecutar<RespuestaPago>(token, sesion => pagos.Pagar(new SolicitudPagoQR { Codigo = codigo, CuentaOrigen = cuentaOrigen, ClaveOrigen = claveOrigen, Importe = importe, ClaveIdempotencia = claveIdempotencia }, sesion!.CodigoEmpleado));

        public RespuestaPagos ListarPagos(string token, string cuenta) =>
                ManejadorSoap.Ejecutar<RespuestaPagos>(token, sesion => pagos.Historial(cuenta));

        public RespuestaPago ConsultarPago(string token, string referencia) =>
                ManejadorSoap.Ejecutar<RespuestaPago>(token, sesion => pagos.Comprobante(referencia ?? string.Empty));

        public RespuestaAgencias ListarAgencias(string token) =>
                ManejadorSoap.Ejecutar<RespuestaAgencias>(token, sesion => agencias.Listar());

        public RespuestaRutas CalcularRutas(string token, string codigoAgencia, double latitud, double longitud) =>
                ManejadorSoap.Ejecutar<RespuestaRutas>(token, sesion => agencias.Rutas(codigoAgencia ?? string.Empty, latitud, longitud));

        private RespuestaImagen ImagenQr(string codigo)
        {
            RespuestaImagen respuesta = Respuesta.Exito<RespuestaImagen>("Imagen generada");
            respuesta.Imagen = pagos.ImagenQr(codigo);
            return respuesta;
        }
    }
}
