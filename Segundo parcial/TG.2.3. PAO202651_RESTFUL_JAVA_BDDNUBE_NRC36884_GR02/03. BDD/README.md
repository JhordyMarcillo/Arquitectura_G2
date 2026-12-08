# 03. BDD: EurekaBank en MySQL 8 sobre Amazon RDS

Mismo modelo de 17 tablas del TI.1.3 (local), ahora en una instancia **Amazon RDS for MySQL 8.4**.

| Archivo | Para qué sirve |
|---|---|
| `Crea_BD.sql` | Crea la base `eurekabank` y las 17 tablas |
| `Carga_Datos.sql` | Carga los datos de prueba |
| `03_Usuario_App.sql` | Crea el usuario `eureka_rest` con permisos limitados (SELECT, INSERT, UPDATE) |

## Cómo cargarla
Con el usuario administrador de RDS (la clave no se guarda en el repositorio):
```bash
mysql -h <endpoint-rds> -u <admin> -p --ssl-mode=REQUIRED < Crea_BD.sql
mysql -h <endpoint-rds> -u <admin> -p --ssl-mode=REQUIRED < Carga_Datos.sql
mysql -h <endpoint-rds> -u <admin> -p --ssl-mode=REQUIRED < 03_Usuario_App.sql   # tras editar <CLAVE_APP>
```
El security group de RDS debe permitir el puerto 3306 desde la IP de quien se conecta.

## Conexión desde el servidor (variables de entorno, sin claves en el código)
```powershell
$env:DB_URL      = "jdbc:mysql://<endpoint-rds>:3306/eurekabank?sslMode=REQUIRED&fallbackToSystemKeyStore=false&serverTimezone=America/Guayaquil"
$env:DB_USER     = "eureka_rest"
$env:DB_PASSWORD = "<clave>"
```

> MySQL en RDS distingue mayúsculas en los nombres de tabla: usa el nombre exacto (`Cuenta`, `Movimiento`, `Usuario`...).

## Datos de prueba
- **Usuarios** (tabla `Usuario`, clave con `SHA1` en hexadecimal): `MONSTER / Monster9`, `cromero / chicho`, `lcastro / flaca`, `aramos / china`, `internet / internet`. `creyes` y `ediaz` están `ANULADO`.
- **Cuentas:** `00100001`, `00100002`, `00200001`, `00200002`, `00200003` (activas) y `00300001` (cancelada). Clave de cuenta: `123456`.
- **Tipos de movimiento:** `003` depósito, `004` retiro, `008` / `009` transferencia (ingreso / salida), `010` cargo por movimiento.
