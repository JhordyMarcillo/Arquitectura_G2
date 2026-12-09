# 04. CLICON: CLICON_EurekaBank_DOTNET_RESTFUL_GR02

Cliente de **consola** EurekaBank (RESTful .NET) en .NET 10 con **Spectre.Console**: banner, menús navegables con flechas, tablas con bordes redondeados, paneles de éxito y error, y colores para ingresos y salidas.

> Este cliente usa las funciones del Mashup (conversión, QR, agencias y rutas) del servidor .NET del TG.1.4; con el servidor Java del TG.1.3 solo funcionan las operaciones bancarias.

## Ejecutar
```bash
dotnet run --project CLICON_EurekaBank_DOTNET_RESTFUL_GR02
# o indicando el servidor:
dotnet run --project CLICON_EurekaBank_DOTNET_RESTFUL_GR02 -- http://localhost:5080/api/eurekabank
```
Servidor por defecto: `http://localhost:5080/api/eurekabank`. También funciona con el servidor REST Java del TI.1.3 (`http://localhost:9180/WS_EurekaBank_JAVA_RESTFUL_GR02/api/eurekabank`): basta cambiar la URL en el inicio de sesión.

## Funcionalidad
- Inicio de sesión con usuario de empleado (prueba: **MONSTER / Monster9**) y **URL del servidor editable**, que se recuerda.
- **Cuentas:** indicadores (cuentas activas y saldo total por moneda) y listado con estado.
- **Movimientos:** saldo, total de ingresos y salidas, e historial con colores (verde ingreso, rojo salida).
- **Operaciones:** depósito, retiro y transferencia con comprobante (nuevo saldo) o mensaje de rechazo con su código.
- Si la sesión expira (`AUTH-002`) vuelve al inicio de sesión.
- **Conversión de monedas:** convierte un importe o el saldo de una cuenta con la tasa de Frankfurter.
- **Pagar con código QR:** se elige el comercio (o se escribe el código del QR), se identifica y se paga; opcionalmente guarda la imagen PNG del QR. Genera la clave de idempotencia.
- **Mis pagos:** historial de pagos con QR, de todas las cuentas o de una.
- **Agencias y rutas:** lista las agencias, calcula rutas con OSRM desde un punto conocido o coordenadas, y dibuja la ruta elegida (más rápida o más corta) como mapa de píxeles con las indicaciones.

## Estructura
| Carpeta | Contenido |
|---|---|
| `ec.edu.monster.controladores` | `ControladorConsola`: flujo de inicio de sesión, menu y operaciones |
| `ec.edu.monster.vistas` | `VistaConsola`: encabezado, tablas, tarjetas y paneles, conversión, pagos y mapa de rutas (Canvas de Spectre.Console) |
| `ec.edu.monster.servicios` | `IServicioEurekaBank` y `ServicioEurekaBankRest` (HttpClient + System.Text.Json) |
| `ec.edu.monster.modelos` | Respuestas del contrato y `ExcepcionServicio` |
