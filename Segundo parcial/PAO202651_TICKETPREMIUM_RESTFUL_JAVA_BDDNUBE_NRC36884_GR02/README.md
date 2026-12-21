# TicketPremium FIFA - RESTful Java + MySQL

| Carpeta | Contenido |
|---|---|
| 03. BDD | DDL (01 crea las bases) y DML (02 carga datos, 03 reinicia la demo) |
| 04. SERVIDOR | `comun` (DTO, cliente REST, mapas) y `servidor` (TicketPremium 5600, Federacion 5601, Banco 5602) |
| 04. CLIWEB | Web en el puerto 5610 |
| 04. CLICON | Consola |
| 04. CLIESC | Escritorio (JavaFX) |
| 04. CLIMOV | Android: `gradlew assembleDebug` en `Movil` |

1. Cargar `03. BDD/DDL/01_Crea_BD.sql` y `03. BDD/DML/02_Carga_Datos.sql` en MySQL.
2. Copiar `03. BDD/.env.ejemplo` como `.env` con los datos de conexion.
3. `.\iniciar.ps1 -Escritorio` (Java 17 o superior y Maven).

Usuarios de prueba: maria.garcia@email.com / Cliente9 (cliente), monster@ticketpremium.com / Monster9 (administrador).

## Documentación (01. UML y 02. MER)

- `01. UML/01. ERS` y `02. ECUD`: documentos Word de requisitos y casos de uso detallados.
- `01. UML/03. DIAGRAMAS`: casos de uso, actividad, secuencia, clases y arquitectura (`.oom`, PowerDesigner).
- `02. MER`: modelos conceptual (`.cdm`), lógico (`.ldm`) y físico (`.pdm`) de las tres bases.
