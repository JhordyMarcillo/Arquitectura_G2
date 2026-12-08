# 03. BDD: EurekaBank en SQL Server (Amazon RDS) + tablas del Mashup

Modelo EurekaBank de **17 tablas** (el mismo del TG.1.2 y de los TI) más **4 tablas** de las funciones del Mashup. La base corre en una instancia de **Amazon RDS for SQL Server** (`arqg2-sqlserver`, us-east-1).

| Archivo | Para qué sirve |
|---|---|
| `Crea_BD.sql` | Crea la base `EUREKABANK`, las 17 tablas y el login de la aplicación `eureka` (la clave llega con `sqlcmd -v EUREKA_PASSWORD=...`) |
| `Carga_Datos.sql` | Datos de prueba del modelo |
| `Crea_Extras.sql` | Tablas `Comercio`, `CodigoQR`, `PagoQR` y `Agencia`, y los tipos de movimiento `011` (pago QR entrada) y `012` (pago QR salida). Es idempotente |
| `Carga_Extras.sql` | Comercios con sus cuentas y QR, y 6 agencias (la de Sangolquí está inactiva a propósito). Es idempotente |
| `Aplicar_BDD_RDS.ps1` | Ejecuta los cuatro scripts contra RDS. `-Recrear` borra y vuelve a crear la base |
| `.env.example` | Plantilla sin claves de la conexión |
| `.env` | Conexión real (**no se versiona**, está en `.gitignore`) |

## Tablas nuevas
| Tabla | Contenido |
|---|---|
| `Comercio` | Comercios que cobran con QR; cada uno tiene una cuenta del banco (`99000001` dólares, `99000002` soles) |
| `CodigoQR` | Token único (UUID) del QR de cada comercio |
| `PagoQR` | Pagos realizados: referencia única, cuentas, importe (> 0), empleado, fecha, clave de idempotencia única |
| `Agencia` | Agencias con coordenadas, horario y servicios; solo las `ACTIVA` salen en el mapa |

La conversión de monedas no necesita tablas: consulta la API Frankfurter.

## Instancia en AWS
Encender y apagar (se factura mientras está encendida; AWS la reinicia sola a los 7 días de estar apagada):
```bash
aws rds start-db-instance --region us-east-1 --db-instance-identifier arqg2-sqlserver
aws rds wait db-instance-available --region us-east-1 --db-instance-identifier arqg2-sqlserver
aws rds stop-db-instance  --region us-east-1 --db-instance-identifier arqg2-sqlserver
```
El security group debe permitir el puerto `1433` desde la IP de quien se conecta. Es una instancia `db.t3.micro` (SQL Server Express): justo después de encender, SQL Server hace verificaciones internas y las consultas con ordenamiento esperan memoria. Por eso las consultas del Mashup usan uniones simples (`OPTION (LOOP JOIN)`) y ordenan en C#.

## Crear la base
```powershell
powershell -ExecutionPolicy Bypass -File .\Aplicar_BDD_RDS.ps1            # crea lo que falte
powershell -ExecutionPolicy Bypass -File .\Aplicar_BDD_RDS.ps1 -Recrear   # empezar de cero
```
Requiere `sqlcmd`. El administrador de la instancia sale de `DB_ADMIN_PASSWORD` o de `%USERPROFILE%\.aws\rds-arqg2-credenciales.txt` (nunca del repositorio).

## Conexión desde el servidor
Orden: variable de entorno `DB_CONNECTION_STRING`, este `.env` y, por último, `appsettings.json` (solo plantilla, sin clave).
`Server=<endpoint>,1433;Database=EUREKABANK;User Id=eureka;Password=<clave>;Encrypt=True;TrustServerCertificate=True;`

## Datos de prueba
- **Usuarios** (clave con `SHA1` en hexadecimal): `MONSTER / Monster9`, `cromero / chicho`, `lcastro / flaca`, `aramos / china`, `internet / internet`.
- **Cuentas:** `00100001` (soles), `00100002` (dólares), `00200001`, `00200002`, `00200003` y `00300001` (cancelada). Clave de cuenta: `123456`.
- **QR de prueba:** `a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0` (Los Andes, dólares) y `7c2e9b40-5d13-4f8a-9e6b-1a2b3c4d5e6f` (TuMonster, soles); el contenido del QR es `EUREKABANK|PAY|<token>`.
