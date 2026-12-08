# 04. CLIWEB: CLIWEB_EurekaBank_DOTNET_RESTFUL_GR02

Cliente **web** EurekaBank (RESTful .NET) en **ASP.NET Core Razor Pages (.NET 10)**. Mismo diseño que el escritorio (login dividido, barra lateral, tarjetas, historial y comprobante) con CSS e iconos SVG propios, sin CDN: funciona en una red local sin internet.

> Este cliente usa las funciones del Mashup (conversión, QR, agencias y rutas) del servidor .NET del TG.1.4; con el servidor Java del TG.1.3 solo funcionan las operaciones bancarias.

## Ejecutar
```bash
dotnet run --project CLIWEB_EurekaBank_DOTNET_RESTFUL_GR02
```
Abrir `http://localhost:5180` (escucha en `0.0.0.0`, accesible desde la red local). Servidor por defecto (`appsettings.json`): `http://localhost:5080/api/eurekabank`. También funciona con el servidor REST Java del TI.1.3 (`http://localhost:8080/WS_EurekaBank_JAVA_RESTFUL_GR02/api/eurekabank`): basta cambiar la URL en el inicio de sesión.

## Funcionalidad
- Inicio de sesión con usuario de empleado (prueba: **MONSTER / Monster9**) y **URL del servidor editable**, que se recuerda.
- **Cuentas:** indicadores (cuentas activas y saldo total por moneda) y listado con estado.
- **Movimientos:** saldo, total de ingresos y salidas, e historial con colores (verde ingreso, rojo salida).
- **Operaciones:** depósito, retiro y transferencia con comprobante (nuevo saldo) o mensaje de rechazo con su código.
- Si la sesión expira (`AUTH-002`) vuelve al inicio de sesión.
- **Conversión:** de un importe o del saldo de una cuenta; monedas desde el servidor.
- **Pagar con QR:** comercios con su imagen QR, **escaneo con la cámara** (html5-qrcode; solo en `localhost` o HTTPS) o código escrito, y comprobante.
- **Mis pagos:** historial de pagos con QR.
- **Agencias:** mapa de OpenStreetMap con Leaflet; ubicación del navegador (con respaldo si se niega el permiso o la página no es HTTPS), rutas alternativas, más rápida y más corta, e indicaciones. El token nunca sale del servidor web: el mapa pide los datos a `?handler=AgenciasJson` y `?handler=RutasJson`.

## Estructura
| Carpeta | Contenido |
|---|---|
| `ec.edu.monster.vistas` | Páginas `Login`, `Index` (cuentas), `Movimientos`, `Operacion/{tipo}`, `Conversion`, `PagoQr`, `Pagos` y `Agencias`, plantilla e `Iconos` |
| `ec.edu.monster.controladores` | `PaginaProtegida` (exige sesión) y `SesionWeb` (token y URL en la sesión del navegador) |
| `wwwroot` | `css/eurekabank.css` y `img/logo.svg` |
| `ec.edu.monster.servicios` | `IServicioEurekaBank` y `ServicioEurekaBankRest` (HttpClient + System.Text.Json) |

Las capturas del cliente están en `05. DOCUMENTACION/CAPTURAS` (se generan con Playwright).
