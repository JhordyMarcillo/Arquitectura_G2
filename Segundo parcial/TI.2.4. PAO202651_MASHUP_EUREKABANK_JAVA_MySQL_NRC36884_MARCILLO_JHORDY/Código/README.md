# Mashup Web EurekaBank (Java + MySQL en la nube)

Taller de Mashups con Apache NetBeans, MySQL en AWS, ORM, POO y patrón MVC.

Estado:

| Parte | Contenido | Estado |
|---|---|---|
| 1 | Banca en línea + conversión de monedas con la API Frankfurter | Terminada y probada |
| 2 | Pagos con código QR a establecimientos | Terminada y probada |
| 3 | Agencias en el mapa y mejor ruta (Leaflet, OpenStreetMap, OSRM) | Terminada y probada |

## Tecnologías
Java 21 (compila con `--release 21`), Jakarta EE 10, Maven, Payara Server, Hibernate ORM 6.6 (JPA),
MySQL 8 (local o Amazon RDS), Jackson, jBCrypt, ZXing, JSP + JSTL, HTML5, CSS3 y JavaScript.

## Estructura (patrón MVC)
```
EurekaBankMashup/
├── src/main/java/com/eurekabank/
│   ├── config/       JpaUtil (EntityManagerFactory), AuthFilter (sesión), AppListener
│   ├── model/        Cliente, Usuario, Cuenta, Movimiento (+ Establecimiento, CodigoQR, Pago, Agencia)
│   ├── repository/   Consultas JPQL con Hibernate
│   ├── service/      Reglas de negocio: AuthService, CuentaService, ConversionService (+ PagoService, QRService, AgenciaService)
│   ├── integration/  FrankfurterClient (API REST externa), QRGenerator (ZXing)
│   └── controller/   Servlets: Login, Logout, Dashboard, Cuenta, Movimiento, ConsultaMovimientos, Conversion (+ QR y agencias)
├── src/main/resources/META-INF/eurekabank-persistence.xml   Unidad de persistencia (Hibernate, RESOURCE_LOCAL)
└── src/main/webapp/WEB-INF/views/                           Vistas JSP
sql/  01_esquema.sql · 02_datos.sql · 03_usuario_app.sql
```

## Base de datos
1. Ejecutar `sql/01_esquema.sql` (crea `eurekabank_db` y las tablas de las tres partes).
2. Ejecutar `sql/02_datos.sql` (datos de prueba).
3. Editar `<CLAVE_APP>` en `sql/03_usuario_app.sql` y ejecutarlo: crea el usuario `eureka_app`, con permisos limitados.

Usuarios de prueba: `jperez` y `mlopez`, contraseña `Eureka2026!` (guardada como hash BCrypt).

## Configuración (sin credenciales en el código)
La aplicación lee la conexión de variables de entorno del proceso de Payara:
```powershell
$env:DB_URL = "jdbc:mysql://<endpoint-rds>:3306/eurekabank_db?sslMode=REQUIRED&fallbackToSystemKeyStore=false&serverTimezone=UTC"
# fallbackToSystemKeyStore=false: evita que el conector envíe a RDS el certificado propio de Payara (unknown_ca)
$env:DB_USER = "eureka_app"
$env:DB_PASSWORD = "<clave>"
```
Si no existen, usa los valores de `eurekabank-persistence.xml` (MySQL local).

## Compilar y desplegar
```powershell
mvn clean package
asadmin start-domain <dominio>
asadmin deploy --force=true --contextroot EurekaBankMashup target\EurekaBankMashup.war
```
Abrir `http://localhost:<puerto>/EurekaBankMashup/login`.

## Ajustes respecto al documento del taller
- **persistence.xml:** se llama `eurekabank-persistence.xml` y lo carga `JpaUtil`. Payara 7 intenta administrar por su
  cuenta cualquier `META-INF/persistence.xml` y falla con Hibernate dentro del WAR (`ClassCircularityError`).
- **Correcciones que el propio documento pide:** `catch (IllegalArgumentException e)` en `MovimientoServlet`,
  `doGet` en `ConversionServlet`, `LoginServlet`, `DashboardServlet`, `LogoutServlet` y la consulta de movimientos
  que verifica que la cuenta sea del cliente.
- **Seguridad agregada:** filtro de sesión, token CSRF en los formularios, nueva sesión al iniciar sesión,
  verificación de propiedad de la cuenta y máximo de USD 10.000 por operación.
- **Resiliencia:** el cliente de Frankfurter guarda la tasa en caché 30 minutos; si la API falla, el panel sigue
  funcionando y la conversión muestra un mensaje claro.

## Pruebas
- `mvn test`: 7 pruebas unitarias de las reglas de negocio (`ReglasNegocioTest`).
- Pruebas funcionales de la Parte 1 contra la aplicación desplegada: ver `Documentación`.
