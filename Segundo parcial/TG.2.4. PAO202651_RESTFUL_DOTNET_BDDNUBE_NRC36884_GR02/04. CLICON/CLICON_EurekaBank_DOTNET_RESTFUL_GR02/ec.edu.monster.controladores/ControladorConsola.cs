using ec.edu.monster.modelos;
using ec.edu.monster.servicios;
using ec.edu.monster.vistas;
using Spectre.Console;
using System.Globalization;

namespace ec.edu.monster.controladores
{
    /// <summary>Flujo del cliente de consola: conexion, inicio de sesion y menu de operaciones.</summary>
    public class ControladorConsola
    {
        private const string OPCION_CUENTAS = "Ver cuentas";
        private const string OPCION_MOVIMIENTOS = "Consultar movimientos";
        private const string OPCION_DEPOSITO = "Registrar deposito";
        private const string OPCION_RETIRO = "Registrar retiro";
        private const string OPCION_TRANSFERENCIA = "Registrar transferencia";
        private const string OPCION_CONVERTIR = "Convertir un importe";
        private const string OPCION_CONVERTIR_SALDO = "Convertir el saldo de una cuenta";
        private const string OPCION_PAGO_QR = "Pagar con codigo QR";
        private const string OPCION_PAGOS = "Ver mis pagos";
        private const string OPCION_AGENCIAS = "Ver agencias";
        private const string OPCION_RUTAS = "Rutas a una agencia";
        private const string OPCION_CERRAR_SESION = "Cerrar sesion";
        private const string OPCION_SALIR = "Salir";

        private readonly IServicioEurekaBank servicio;
        private readonly string subtitulo;

        public ControladorConsola(IServicioEurekaBank servicio, string subtitulo)
        {
            this.servicio = servicio;
            this.subtitulo = subtitulo;
        }

        public async Task EjecutarAsync()
        {
            while (true)
            {
                if (!await IniciarSesionAsync())
                {
                    return;
                }
                if (!await MenuPrincipalAsync())
                {
                    return;
                }
            }
        }

        // ------------------------------------------------------------------ inicio de sesion

        private async Task<bool> IniciarSesionAsync()
        {
            while (true)
            {
                VistaConsola.Encabezado(subtitulo, servidor: servicio.UrlServidor);
                VistaConsola.Titulo("Inicio de sesion");

                // Enter deja la actual; basta escribir la IP del servidor o la direccion completa
                string servidor = AnsiConsole.Prompt(new TextPrompt<string>("[grey]Servidor (Enter o la IP)[/]")
                        .DefaultValue(servicio.UrlServidor).ShowDefaultValue(true)).Trim();
                if (servidor.StartsWith("http"))
                {
                    servicio.UrlServidor = servidor;
                }
                else if (System.Net.IPAddress.TryParse(servidor, out _))
                {
                    var direccion = new UriBuilder(servicio.UrlServidor) { Host = servidor };
                    servicio.UrlServidor = direccion.Uri.ToString();
                }
                string usuario = AnsiConsole.Prompt(new TextPrompt<string>("Usuario"));
                string clave = AnsiConsole.Prompt(new TextPrompt<string>("Clave").Secret());

                try
                {
                    RespuestaAutenticacion sesion = await ConEsperaAsync("Verificando credenciales...",
                            () => servicio.IniciarSesionAsync(usuario, clave));
                    AnsiConsole.MarkupLine($"\n[green]✔[/] Bienvenido, [bold]{Markup.Escape(sesion.NombreEmpleado)}[/]");
                    await Task.Delay(700);
                    return true;
                }
                catch (ExcepcionServicio e)
                {
                    AnsiConsole.WriteLine();
                    VistaConsola.Error(e);
                    if (!AnsiConsole.Confirm("¿Intentar nuevamente?"))
                    {
                        return false;
                    }
                }
            }
        }

        // ------------------------------------------------------------------ menu

        /// <summary>Devuelve false si el usuario elige salir de la aplicacion.</summary>
        private async Task<bool> MenuPrincipalAsync()
        {
            while (servicio.Sesion is not null)
            {
                VistaConsola.Encabezado(subtitulo, servicio.Sesion);
                string opcion = AnsiConsole.Prompt(new SelectionPrompt<string>()
                        .Title("[bold]¿Que desea hacer?[/]")
                        .HighlightStyle(new Style(Color.White, new Color(29, 78, 216)))
                        .AddChoiceGroup("Consultas", OPCION_CUENTAS, OPCION_MOVIMIENTOS)
                        .AddChoiceGroup("Operaciones", OPCION_DEPOSITO, OPCION_RETIRO, OPCION_TRANSFERENCIA)
                        .AddChoiceGroup("Servicios", OPCION_CONVERTIR, OPCION_CONVERTIR_SALDO, OPCION_PAGO_QR, OPCION_PAGOS,
                                OPCION_AGENCIAS, OPCION_RUTAS)
                        .AddChoiceGroup("Sesion", OPCION_CERRAR_SESION, OPCION_SALIR));

                if (opcion == OPCION_SALIR)
                {
                    return false;
                }
                if (opcion == OPCION_CERRAR_SESION)
                {
                    servicio.CerrarSesion();
                    return true;
                }

                VistaConsola.Encabezado(subtitulo, servicio.Sesion);
                VistaConsola.Titulo(opcion);
                try
                {
                    await (opcion switch
                    {
                        OPCION_CUENTAS => MostrarCuentasAsync(),
                        OPCION_MOVIMIENTOS => MostrarMovimientosAsync(),
                        OPCION_DEPOSITO => DepositarAsync(),
                        OPCION_RETIRO => RetirarAsync(),
                        OPCION_TRANSFERENCIA => TransferirAsync(),
                        OPCION_CONVERTIR => ConvertirImporteAsync(),
                        OPCION_CONVERTIR_SALDO => ConvertirSaldoAsync(),
                        OPCION_PAGO_QR => PagarConQrAsync(),
                        OPCION_PAGOS => MostrarPagosAsync(),
                        OPCION_AGENCIAS => MostrarAgenciasAsync(),
                        _ => MostrarRutasAsync()
                    });
                }
                catch (ExcepcionServicio e)
                {
                    VistaConsola.Error(e);
                    if (e.RequiereLogin)
                    {
                        VistaConsola.Informacion("Debe iniciar sesion nuevamente.");
                    }
                }
                VistaConsola.Pausa();
            }
            return true;
        }

        // ------------------------------------------------------------------ opciones

        private async Task MostrarCuentasAsync()
        {
            RespuestaCuentas respuesta = await ConEsperaAsync("Consultando cuentas...", servicio.ListarCuentasAsync);
            VistaConsola.Cuentas(respuesta.Cuentas);
        }

        private async Task MostrarMovimientosAsync()
        {
            string cuenta = PedirCuenta("Numero de cuenta");
            RespuestaMovimientos respuesta = await ConEsperaAsync("Consultando movimientos...",
                    () => servicio.ConsultarMovimientosAsync(cuenta));
            VistaConsola.Movimientos(respuesta);
        }

        private async Task DepositarAsync()
        {
            string cuenta = PedirCuenta("Cuenta a depositar");
            decimal importe = PedirImporte();
            if (!Confirmar($"Depositar {importe.ToString("0.00", CultureInfo.InvariantCulture)} en la cuenta {cuenta}"))
            {
                return;
            }
            RespuestaOperacion respuesta = await ConEsperaAsync("Registrando deposito...",
                    () => servicio.DepositarAsync(cuenta, importe));
            VistaConsola.Exito("Deposito registrado", respuesta, await SimboloAsync(cuenta));
        }

        private async Task RetirarAsync()
        {
            string cuenta = PedirCuenta("Cuenta a retirar");
            string clave = AnsiConsole.Prompt(new TextPrompt<string>("Clave de la cuenta").Secret());
            decimal importe = PedirImporte();
            if (!Confirmar($"Retirar {importe.ToString("0.00", CultureInfo.InvariantCulture)} de la cuenta {cuenta}"))
            {
                return;
            }
            RespuestaOperacion respuesta = await ConEsperaAsync("Registrando retiro...",
                    () => servicio.RetirarAsync(cuenta, clave, importe));
            VistaConsola.Exito("Retiro registrado", respuesta, await SimboloAsync(cuenta));
        }

        private async Task TransferirAsync()
        {
            string origen = PedirCuenta("Cuenta de origen");
            string clave = AnsiConsole.Prompt(new TextPrompt<string>("Clave de la cuenta de origen").Secret());
            string destino = PedirCuenta("Cuenta de destino");
            decimal importe = PedirImporte();
            if (!Confirmar($"Transferir {importe.ToString("0.00", CultureInfo.InvariantCulture)} de {origen} a {destino}"))
            {
                return;
            }
            RespuestaOperacion respuesta = await ConEsperaAsync("Registrando transferencia...",
                    () => servicio.TransferirAsync(origen, clave, destino, importe));
            VistaConsola.Exito("Transferencia registrada", respuesta, await SimboloAsync(origen));
        }

        // ------------------------------------------------------------------ servicios del Mashup

        private async Task ConvertirImporteAsync()
        {
            List<string> monedas = (await ConEsperaAsync("Consultando monedas...", servicio.ListarMonedasAsync)).Monedas;
            string de = AnsiConsole.Prompt(new SelectionPrompt<string>().Title("Moneda de [bold]origen[/]").AddChoices(monedas));
            string a = AnsiConsole.Prompt(new SelectionPrompt<string>().Title("Moneda de [bold]destino[/]").AddChoices(monedas.Where(m => m != de)));
            decimal monto = PedirImporte();
            RespuestaConversion r = await ConEsperaAsync("Consultando la tasa de cambio...", () => servicio.ConvertirAsync(de, a, monto));
            VistaConsola.Conversion(r);
        }

        private async Task ConvertirSaldoAsync()
        {
            string cuenta = PedirCuenta("Numero de cuenta");
            List<string> monedas = (await ConEsperaAsync("Consultando monedas...", servicio.ListarMonedasAsync)).Monedas;
            string a = AnsiConsole.Prompt(new SelectionPrompt<string>().Title("Convertir el saldo a").AddChoices(monedas));
            RespuestaConversion r = await ConEsperaAsync("Convirtiendo el saldo...", () => servicio.ConvertirSaldoAsync(cuenta, a));
            VistaConsola.Conversion(r);
        }

        private async Task PagarConQrAsync()
        {
            List<DatosComercio> comercios = (await ConEsperaAsync("Consultando comercios...", servicio.ListarComerciosAsync)).Comercios;
            const string MANUAL = "Escribir el codigo del QR";
            Dictionary<string, DatosComercio> opciones = comercios.ToDictionary(c => $"{c.Nombre} (cobra en {c.Moneda})");
            string eleccion = AnsiConsole.Prompt(new SelectionPrompt<string>()
                    .Title("[bold]Comercio[/] (la camara no se usa en la consola: elija el comercio o escriba su codigo)")
                    .AddChoices(opciones.Keys.Append(MANUAL)));

            string codigo;
            if (eleccion == MANUAL)
            {
                codigo = AnsiConsole.Prompt(new TextPrompt<string>("Codigo del QR (EUREKABANK|PAY|...)"));
            }
            else
            {
                DatosComercio elegido = opciones[eleccion];
                codigo = elegido.Contenido;
                if (AnsiConsole.Confirm("¿Guardar la imagen del QR de este comercio como archivo PNG?", false))
                {
                    byte[] imagen = await ConEsperaAsync("Descargando el QR...", () => servicio.ObtenerImagenQrAsync(elegido.Token));
                    string ruta = Path.GetFullPath($"QR_{elegido.Codigo}.png");
                    await File.WriteAllBytesAsync(ruta, imagen);
                    VistaConsola.Informacion("QR guardado en " + ruta);
                }
            }

            DatosComercio comercio = (await ConEsperaAsync("Identificando el comercio...", () => servicio.IdentificarQrAsync(codigo))).Comercio!;
            AnsiConsole.MarkupLine($"Comercio: [bold]{Markup.Escape(comercio.Nombre)}[/] · cobra en [bold]{comercio.Moneda}[/]\n");

            string cuenta = PedirCuenta("Cuenta de origen");
            string clave = AnsiConsole.Prompt(new TextPrompt<string>("Clave de la cuenta").Secret());
            decimal importe = PedirImporte();
            if (!Confirmar($"Pagar {importe.ToString("0.00", CultureInfo.InvariantCulture)} a {comercio.Nombre} desde la cuenta {cuenta}"))
            {
                return;
            }
            RespuestaPago r = await ConEsperaAsync("Registrando el pago...",
                    () => servicio.PagarConQrAsync(codigo, cuenta, clave, importe, Guid.NewGuid().ToString()));
            VistaConsola.Pago(r);
        }

        private async Task MostrarPagosAsync()
        {
            string cuenta = AnsiConsole.Prompt(new TextPrompt<string>("Cuenta (Enter para ver todos los pagos)").AllowEmpty());
            RespuestaPagos r = await ConEsperaAsync("Consultando pagos...", () => servicio.ListarPagosAsync(cuenta));
            VistaConsola.Pagos(r.Pagos);
        }

        private async Task MostrarAgenciasAsync()
        {
            RespuestaAgencias r = await ConEsperaAsync("Consultando agencias...", servicio.ListarAgenciasAsync);
            VistaConsola.Agencias(r.Agencias);
        }

        private async Task MostrarRutasAsync()
        {
            List<DatosAgencia> agencias = (await ConEsperaAsync("Consultando agencias...", servicio.ListarAgenciasAsync)).Agencias;
            Dictionary<string, DatosAgencia> opciones = agencias.ToDictionary(a => $"{a.Nombre} · {a.Direccion}");
            const string libre = "Otro destino (escribir coordenadas)";
            string eleccion = AnsiConsole.Prompt(new SelectionPrompt<string>().Title("[bold]Destino[/]: agencia u otro punto").AddChoices(opciones.Keys.Append(libre)));
            string codigoDestino;
            if (eleccion == libre)
            {
                double latFin = AnsiConsole.Prompt(new TextPrompt<double>("Latitud de llegada (ej. -0.1807)"));
                double lonFin = AnsiConsole.Prompt(new TextPrompt<double>("Longitud de llegada (ej. -78.4678)"));
                codigoDestino = FormattableString.Invariant($"PUNTO:{latFin:0.000000},{lonFin:0.000000}");
            }
            else
            {
                codigoDestino = opciones[eleccion].Codigo;
            }

            // La consola no tiene GPS: se elige un punto de partida conocido o se escriben las coordenadas
            (string Nombre, double Lat, double Lon)[] puntos =
            {
                ("Plaza Grande (centro de Quito)", -0.2201, -78.5123),
                ("Parque La Carolina", -0.1807, -78.4840),
                ("Terminal Quitumbe", -0.2950, -78.5560),
                ("Otro punto (escribir coordenadas)", 0, 0)
            };
            string punto = AnsiConsole.Prompt(new SelectionPrompt<string>().Title("[bold]Punto de partida[/]").AddChoices(puntos.Select(p => p.Nombre)));
            double lat, lon;
            if (punto == puntos[^1].Nombre)
            {
                lat = AnsiConsole.Prompt(new TextPrompt<double>("Latitud (ej. -0.2105)"));
                lon = AnsiConsole.Prompt(new TextPrompt<double>("Longitud (ej. -78.4912)"));
            }
            else
            {
                (_, lat, lon) = puntos.First(p => p.Nombre == punto);
            }

            RespuestaRutas r = await ConEsperaAsync("Calculando rutas con OSRM...", () => servicio.ObtenerRutasAsync(codigoDestino, lat, lon));
            VistaConsola.Rutas(r);

            string[] criterios = { "La mas rapida", "La mas corta" };
            string criterio = AnsiConsole.Prompt(new SelectionPrompt<string>().Title("\n¿Que ruta desea ver en el mapa?").AddChoices(criterios));
            DatosRuta elegida = criterio == criterios[0] ? r.Rutas.First(x => x.MasRapida) : r.Rutas.First(x => x.MasCorta);
            VistaConsola.MapaRuta(r, elegida);
            SeguirRecorrido(elegida);
        }

        /// <summary>La consola no tiene GPS: se escribe la posicion actual y se informa cuanto falta por la ruta.</summary>
        private static void SeguirRecorrido(DatosRuta ruta)
        {
            System.Globalization.CultureInfo c = System.Globalization.CultureInfo.InvariantCulture;
            while (ruta.Trazado.Count > 1)
            {
                string texto = AnsiConsole.Prompt(new TextPrompt<string>("Posicion actual latitud,longitud (Enter para salir)").AllowEmpty()).Trim();
                if (texto.Length == 0) return;
                string[] p = texto.Split(',');
                if (p.Length != 2 || !double.TryParse(p[0], System.Globalization.NumberStyles.Float, c, out double lat)
                        || !double.TryParse(p[1], System.Globalization.NumberStyles.Float, c, out double lon))
                {
                    AnsiConsole.MarkupLine("[red]Escriba dos numeros separados por coma, por ejemplo -0.2000,-78.4900[/]");
                    continue;
                }
                List<double[]> t = ruta.Trazado;
                int cerca = Enumerable.Range(0, t.Count).MinBy(i => Metros(lat, lon, t[i][0], t[i][1]));
                if (Metros(lat, lon, t[^1][0], t[^1][1]) < 40) { AnsiConsole.MarkupLine("[green]Ha llegado a su destino.[/]"); continue; }
                double resto = Metros(lat, lon, t[cerca][0], t[cerca][1]);
                for (int i = cerca; i + 1 < t.Count; i++) resto += Metros(t[i][0], t[i][1], t[i + 1][0], t[i + 1][1]);
                double min = ruta.DistanciaMetros > 0 ? ruta.DuracionSegundos * resto / ruta.DistanciaMetros / 60 : 0;
                string distancia = resto >= 1000 ? $"{resto / 1000:0.0} km" : $"{resto:0} m";
                AnsiConsole.MarkupLine($"[bold]Faltan {distancia}[/] (aprox. {min:0} min)");
            }
        }

        private static double Metros(double lat1, double lon1, double lat2, double lon2)
        {
            double x = (lon2 - lon1) * Math.PI / 180 * Math.Cos((lat1 + lat2) * Math.PI / 360);
            double y = (lat2 - lat1) * Math.PI / 180;
            return Math.Sqrt(x * x + y * y) * 6371000;
        }

        // ------------------------------------------------------------------ utilidades

        private static string PedirCuenta(string etiqueta) =>
                AnsiConsole.Prompt(new TextPrompt<string>(etiqueta)
                        .Validate(c => c.Trim().Length == 8 && c.Trim().All(char.IsDigit)
                                ? ValidationResult.Success()
                                : ValidationResult.Error("[red]La cuenta tiene 8 digitos[/]"))).Trim();

        private static decimal PedirImporte()
        {
            string texto = AnsiConsole.Prompt(new TextPrompt<string>("Importe")
                    .Validate(t => decimal.TryParse(t.Replace(',', '.'), NumberStyles.Number, CultureInfo.InvariantCulture, out decimal v) && v > 0
                            ? ValidationResult.Success()
                            : ValidationResult.Error("[red]Ingrese un importe mayor a cero (ej. 150.50)[/]")));
            return decimal.Parse(texto.Replace(',', '.'), CultureInfo.InvariantCulture);
        }

        private static bool Confirmar(string accion)
        {
            AnsiConsole.WriteLine();
            return AnsiConsole.Confirm($"¿Confirma? [bold]{Markup.Escape(accion)}[/]");
        }

        /// <summary>Simbolo de la moneda de la cuenta, para mostrar el nuevo saldo.</summary>
        private async Task<string> SimboloAsync(string cuenta)
        {
            try
            {
                RespuestaCuentas cuentas = await servicio.ListarCuentasAsync();
                return cuentas.Cuentas.FirstOrDefault(c => c.Codigo == cuenta)?.SimboloMoneda ?? "S/";
            }
            catch (ExcepcionServicio)
            {
                return "S/";
            }
        }

        private static Task<T> ConEsperaAsync<T>(string mensaje, Func<Task<T>> accion) =>
                AnsiConsole.Status().Spinner(Spinner.Known.Dots).SpinnerStyle(new Style(new Color(29, 78, 216)))
                        .StartAsync(mensaje, _ => accion());
    }
}
