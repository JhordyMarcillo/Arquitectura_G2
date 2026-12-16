# TicketPremium FIFA - RESTful Java + MySQL

| Carpeta | Contenido |
|---|---|
| 03. BDD | 01 crea las bases, 02 carga datos, 03 reinicia la demo |
| 04. SERVIDOR | `comun` (DTO, cliente REST, mapas) y `servidor` (TicketPremium 5600, Federacion 5601, Banco 5602) |
| 04. CLIWEB | Web en el puerto 5610 |
| 04. CLICON | Consola |
| 04. CLIESC | Escritorio (JavaFX) |
| 04. CLIMOV | Android: `gradlew assembleDebug` en `Movil` |

1. Cargar `01_Crea_BD.sql` y `02_Carga_Datos.sql` en MySQL.
2. Copiar `03. BDD/.env.ejemplo` como `.env` con los datos de conexion.
3. `.\iniciar.ps1 -Escritorio` (Java 17 o superior y Maven).

Usuarios de prueba: maria.garcia@email.com / Cliente9 (cliente), monster@ticketpremium.com / Monster9 (administrador).
