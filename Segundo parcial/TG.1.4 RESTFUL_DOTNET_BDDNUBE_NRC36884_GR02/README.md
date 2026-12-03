# TG.1.4 RESTful .NET con BDD en la nube + funciones del Mashup: EurekaBank

| Dato | Valor |
|---|---|
| Período / NRC / Grupo | PAO202651 / 36884 / GR02 |
| Tecnología | RESTful, C# (.NET 10) |
| Base de datos | SQL Server en Amazon RDS (ver `03. BDD`) |
| Sesión | Token Bearer con el usuario `MONSTER` / `Monster9` |
| Estado | Servidor y 4 clientes con las funciones del Mashup; servidor y cliente web probados contra RDS |

Es el TI.1.4 (servicio REST con consola, escritorio, móvil y web) con la base en la nube y las tres funciones del Mashup EurekaBank:

| Función | Qué hace | Servicio externo |
|---|---|---|
| Conversión de monedas | Convierte importes y saldos de cuentas (PEN, USD, EUR, GBP, JPY, CAD, MXN, COP, BRL, CHF, CNY) | API Frankfurter (caché de 30 min) |
| Pagos con QR | Comercios con código QR; el pago descuenta de la cuenta del cliente (más el costo por movimiento) y acredita la del comercio en una transacción; clave de idempotencia para no cobrar dos veces | QR con QRCoder |
| Agencias y rutas | Agencias desde SQL Server, rutas alternativas, la más rápida y la más corta, con indicaciones paso a paso | OpenStreetMap (Leaflet) y OSRM |

## Contenido
| Carpeta | Qué contiene |
|---|---|
| `01. UML` | ERS, ECUD y diagramas UML del TI.1.4 (base) |
| `02. MER` | Modelo entidad-relación del TI.1.4 (base) |
| `03. BDD` | Scripts de SQL Server en RDS: las 17 tablas del modelo EurekaBank y 4 tablas del Mashup |
| `04. SERVIDOR` | Servicio web `WS_EurekaBank_DOTNET_RESTFUL_GR02` y sus pruebas (21) |
| `04. CLICON` | Cliente de consola (Spectre.Console; el mapa se dibuja en la consola) |
| `04. CLIESC` | Cliente de escritorio WPF (mapa con WebView2) |
| `04. CLIMOV` | Cliente móvil MAUI (Android y Windows; mapa en WebView, GPS del teléfono) |
| `04. CLIWEB` | Cliente web Razor Pages (mapa con Leaflet, cámara para escanear QR) |
| `05. DOCUMENTACION` | Manuales, capturas y pruebas |

## Servicio REST (`/api/eurekabank`, todo con `Authorization: Bearer <token>` salvo el login)
| Método y ruta | Función |
|---|---|
| `POST login` | Inicia sesión y devuelve el token |
| `GET cuentas`, `GET cuentas/{c}/movimientos` | Consultas (TI.1.4) |
| `POST depositos`, `retiros`, `transferencias` | Operaciones (TI.1.4) |
| `GET conversion/monedas`, `GET conversion/tasa?de=&a=` | Monedas y tasa |
| `POST conversion`, `GET cuentas/{c}/conversion?a=` | Convierte un importe o el saldo de una cuenta |
| `GET comercios`, `GET qr/{codigo}`, `GET qr/{codigo}/imagen` | Comercios, identificar un QR y su imagen PNG |
| `POST pagos/qr`, `GET pagos`, `GET pagos/{referencia}` | Pagar con QR, historial y comprobante |
| `GET agencias`, `GET agencias/{codigo}/rutas?latitud=&longitud=` | Agencias activas y rutas hasta una agencia |

Códigos nuevos: `QR-001` comercio no existe, `QR-002` QR mal formado, `QR-003` pago no existe, `AGE-001` agencia no existe, `EXT-001` servicio externo no disponible.

## Ejecutar
1. Encender la instancia `arqg2-sqlserver` de RDS y autorizar la IP en el security group (ver `03. BDD/README.md`).
2. Servidor: `dotnet run --no-launch-profile --urls http://0.0.0.0:5080` en `04. SERVIDOR/.../WS_EurekaBank_DOTNET_RESTFUL_GR02` (lee la conexión de `DB_CONNECTION_STRING` o de `03. BDD/.env`).
3. Clientes: apuntan por defecto a `http://localhost:5080/api/eurekabank`. Con otro servidor: argumento en la consola, campo "Servidor" en el login de escritorio y web, o `UrlServidor` en `appsettings.json` del web.
   - Web: `dotnet run --no-launch-profile --urls http://0.0.0.0:5090` y abrir `http://localhost:5090`.
   - La cámara para escanear QR y la ubicación del navegador solo funcionan en `localhost` o HTTPS. Si no hay ubicación, el mapa parte del centro de Quito y se puede mover con un clic.

Usuario de prueba: `MONSTER` / `Monster9`. Cuentas: `00100001` (soles), `00100002` (dólares), `00200001`, `00200002`, `00200003`; clave `123456`. Comercios: Los Andes (dólares) y TuMonster (soles).
