# TG.2.5 Mashup EurekaBank — Java + MySQL en Amazon RDS (GR02)

Aplicación web **EurekaBankMashup** que combina los datos de EurekaBank (MySQL en Amazon RDS) con servicios
externos: tasas de cambio de **Frankfurter**, mapa de **OpenStreetMap** y rutas de **OSRM**. Cubre las tres
partes de la guía del docente (`TALLER MASHUP EUREKABANK JAVA_MySQL.docx`):

1. Mashup bancario: login, cuentas, depósitos y retiros, movimientos y conversión de saldos.
2. Pagos con código QR a establecimientos (ZXing + html5-qrcode), con comprobante e historial.
3. Localizador de agencias con geolocalización y la mejor ruta (Leaflet + OSRM).

## Carpetas

| Carpeta | Contenido |
|---|---|
| `01. UML` | Requisitos (ERS), casos de uso detallados (ECUD) y diagramas UML de PowerDesigner |
| `02. MER` | Modelo de datos conceptual, lógico y físico (PowerDesigner) |
| `03. BDD` | `01_esquema.sql`, `02_datos.sql` y `crear_bdd_nube.ps1` (crea la base en RDS y el usuario de la app) |
| `04. SERVIDOR/EurekaBankMashup` | Proyecto Maven (WAR) para NetBeans: MVC con Servlets, JSP, Hibernate 7 / JPA 3.2 |
| `05. DOCUMENTACION` | Informe Word, presentación, capturas y pruebas funcionales |
| `MASHUP_JAVA_BDDNUBE_MYSQL_GR02.sws` | Espacio de trabajo de PowerDesigner: abre los 5 proyectos UML y los 3 modelos de datos |
| `MENU_MASHUP.bat` | Menú: actualizar IP en AWS, login AWS, crear la base, levantar y detener el proyecto |

## Requisitos

JDK 21, Maven 3.9 (el de NetBeans sirve), Payara Server 7, MySQL Workbench (trae `mysql.exe`) y AWS CLI.

## Cómo ejecutarlo

1. `MENU_MASHUP.bat` → **2** (login AWS) y **1** (autorizar la IP de esta red en el grupo de seguridad).
2. **3** solo la primera vez: crea `eurekabank_db` en RDS, carga los datos de prueba y guarda la conexión en
   `%USERPROFILE%\.eurekabank\mashup.properties` (fuera del repositorio; no subir a Git).
3. **4**: compila (con pruebas unitarias), despliega en Payara y abre `http://localhost:8080/EurekaBankMashup/`.

La aplicación lee la conexión de ese archivo o de las variables `MASHUP_DB_URL`, `MASHUP_DB_USER` y
`MASHUP_DB_PASSWORD`. Sin ese archivo no arranca: hay que pedir la conexión al dueño de la instancia RDS
o crear la base en otra instancia con `crear_bdd_nube.ps1 -Servidor <host> -Admin <usuario>`.

## Usuarios de prueba (datos ficticios)

| Usuario | Contraseña | Rol |
|---|---|---|
| `gcaceres`, `dcepeda`, `jmarcillo` | `Eureka2026!` | Cliente |
| `admin` | `Admin2026!` | Administrador (establecimientos y QR) |

## Diferencias con la guía

- **Payara 7 + Hibernate 7.4** (la guía usa Payara 6 + Hibernate 6.6): Payara 7 implementa Jakarta EE 11 / JPA 3.2.
- La unidad de persistencia se define con **`PersistenceConfiguration`** (JPA 3.2) en `JpaUtil`, no con
  `persistence.xml`: Payara procesa cualquier `persistence.xml` del WAR y creaba su propia fábrica, lo que hacía
  fallar el despliegue con Hibernate empaquetado.
- Las credenciales no están en el código; el usuario de la app solo tiene permisos DML y SSL obligatorio.
- Se usa la instancia RDS que el grupo ya tiene (`gpcaceres-mysql`), con un esquema nuevo, para ahorrar créditos.
