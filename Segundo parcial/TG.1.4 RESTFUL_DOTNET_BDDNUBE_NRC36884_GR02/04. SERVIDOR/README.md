# 04. SERVIDOR: WS_EurekaBank_DOTNET_RESTFUL_GR02

Servicio REST de EurekaBank en **ASP.NET Core (.NET 10)** sobre **SQL Server en Amazon RDS**, con las funciones del Mashup (conversión de monedas con Frankfurter, pagos con QR y agencias con rutas de OSRM). Cumple el contrato común del grupo: [`CONTRATO_EUREKABANK_GR02.md`](../../CONTRATO_EUREKABANK_GR02.md).

## Ejecutar
```bash
# 1. Base de datos (una sola vez): encender RDS y aplicar los scripts
cd "../03. BDD" && powershell -ExecutionPolicy Bypass -File .\Aplicar_BDD_RDS.ps1

# 2. Servidor: escucha en http://0.0.0.0:5080 (accesible desde la red local)
dotnet run --project WS_EurekaBank_DOTNET_RESTFUL_GR02/WS_EurekaBank_DOTNET_RESTFUL_GR02
```
URL base: `http://localhost:5080/api/eurekabank`.

**Cadena de conexión.** Se busca en este orden:
1. La variable de entorno `DB_CONNECTION_STRING`.
2. El `.env` de `03. BDD`.
3. `appsettings.json`.

Los endpoints del Mashup están en `ControladorMashup`; los servicios externos, en `ec.edu.monster.integracion` (`ClienteFrankfurter`, `ClienteOsrm`). Detalle de rutas y códigos de error en el README de la carpeta raíz.

## Arquitectura
| Carpeta (namespace) | Contenido |
|---|---|
| `ec.edu.monster.controladores.api` | `ControladorEurekaBank`: rutas REST |
| `ec.edu.monster.controladores.manejadores` | `ManejadorAutenticacion` (token Bearer), `ManejadorErrores` (respuesta de error uniforme) y `PermitirAnonimo` |
| `ec.edu.monster.datos` | `AccesoDB`, `ConfiguracionBaseDatos` y repositorios de `Usuario`, `Cuenta` y `Movimiento` (ADO.NET con parámetros) |
| `ec.edu.monster.modelos.utilidades` | Solicitudes, respuestas, `DatosCuenta`, `DatosMovimiento`, `CodigosRespuesta`, `ExcepcionNegocio` e `IServicioOperaciones` |
| `ec.edu.monster.modelos.utilidades.enums` | `EstadoCuenta`, `EstadoToken` y `TipoMovimiento` |
| `ec.edu.monster.modelos.utilidades.mapeadores` | Conversión de filas a objetos y de tipo de movimiento a código (`003`, `004`, `008`, `009`, `010`) |
| `ec.edu.monster.pruebas` | `EurekaBank.http`: peticiones de prueba manual |
| `ec.edu.monster.seguridad` | `AdministradorTokens`, `CifradoClave` (SHA1, igual que en MySQL) y `ConfiguracionCors` |
| `ec.edu.monster.servicios` | `ServicioAutenticacion`, `ServicioCuentas` y `ServicioOperaciones` (depósito, retiro y transferencia, cada uno en una transacción con bloqueo de fila) |

Respecto al TI.1.4 SIN BDD se agrega la carpeta `datos`, que es la capa de acceso a la base.

## Pruebas
- `dotnet test`: 10 pruebas unitarias (cifrado, tokens y reglas de importe, clave y saldo).
- `python "../05. DOCUMENTACION/PRUEBAS/pruebas_api.py" http://localhost:5080/api/eurekabank resultados.json`: **37/37 pruebas funcionales correctas** contra la base en Amazon RDS (operaciones bancarias, conversión, pagos con QR, agencias y rutas, y sus errores).
