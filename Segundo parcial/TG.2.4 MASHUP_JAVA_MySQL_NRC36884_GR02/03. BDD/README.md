# 03. BDD
Base `eurekabank_db` en Amazon RDS for MySQL 8.4.

| Archivo | Para qué sirve |
|---|---|
| `01_esquema.sql` | Crea las 8 tablas |
| `02_datos.sql` | Datos de prueba (ficticios) |
| `crear_bdd_nube.ps1` | Crea la base y el usuario de la aplicación en RDS y guarda la conexión en `%USERPROFILE%\.eurekabank\mashup.properties` (fuera del repositorio). Pide la clave del administrador; no la guarda. |
