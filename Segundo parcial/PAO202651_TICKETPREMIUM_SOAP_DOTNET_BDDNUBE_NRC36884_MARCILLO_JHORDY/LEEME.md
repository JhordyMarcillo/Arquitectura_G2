# TicketPremium FIFA 2026 (Marcillo Jhordy) - SOAP .NET + SQL Server en AWS

## Levantar
1. Encender la instancia RDS `arqg2-sqlserver` y autorizar la IP actual (puerto 1433). Esperar unos 20 minutos tras encender.
2. Ejecutar `INICIAR.bat` (servidores 5400/5401/5402 y web 5410).
3. Clientes:
   - Escritorio: `dotnet run --project "04. CLIESC\Escritorio"`
   - Consola: `dotnet run --project "04. CLICON\Consola"`
   - Movil (celular por USB): `dotnet build "04. CLIMOV\Movil" -t:Run` y en "Servidor" escribir la IP de la PC.

La cadena de conexion va en `03. BDD\.env` (no se sube al repositorio): `DB_FIFA`, `DB_BANCO`, `DB_TICKET`.

## Usuarios
| Correo | Clave | Uso |
|---|---|---|
| mauricio.campana@email.com | Monster9 | demo: compra al contado y a credito |
| monster@ticketpremium.com | Monster9 | administrador (CRUD y reporte) |

Las claves de los demas clientes estan en la cabecera de `03. BDD\04_Ajustes_MARCILLO_JHORDY.sql`.

## Base de datos
Scripts en `03. BDD`, en orden 01 a 05. `06_Reinicia_Demo.sql` borra las compras de prueba antes de presentar.

## Pago en efectivo con QR
La compra queda PENDIENTE. Al escanear el QR con el celular (misma red) se abre la caja en la web;
al confirmar, la factura pasa a PAGADA. La web debe estar levantada.

## Casos de credito directo
| Correo | Clave | Resultado |
|---|---|---|
| maria.garcia@email.com | Cliente9 | aprobado, maximo $1800 |
| mauricio.campana@email.com | Monster9 | aprobado, maximo $3600 |
| carlos.lopez@email.com | Cliente9 | rechazado: ya tiene un credito activo |
| pedro.ramirez@email.com | Cliente9 | rechazado: hombre menor de 25 |
| ana@email.com, pedro@email.com | Cliente9 | rechazado: no es cliente del banco |

Tambien se rechaza si el total supera el maximo o el plazo no esta entre 3 y 18 meses.
Las compras no se anulan desde las aplicaciones. Para limpiar las de prueba: `03. BDD\06_Reinicia_Demo.sql`.
