# TicketPremium FIFA - RESTful Java + MySQL

| Carpeta | Contenido |
|---|---|
| 03. BDD | Solo `.env.ejemplo` (plantilla de conexion a la base) |
| 04. SERVIDOR | `comun` (DTO, cliente REST, mapas) y `servidor` (TicketPremium 5600, Federacion 5601, Banco 5602) |
| 04. CLIWEB | Web en el puerto 5610 |
| 04. CLICON | Consola |
| 04. CLIESC | Escritorio (JavaFX) |
| 04. CLIMOV | Android: `gradlew assembleDebug` en `Movil` |

1. Copiar `03. BDD/.env.ejemplo` como `.env` con los datos de conexion.
2. `.\iniciar.ps1 -Escritorio` (Java 17 o superior y Maven).

Usuarios de prueba: maria.garcia@email.com / Cliente9 (cliente), monster@ticketpremium.com / Monster9 (administrador).

## Documentación (01. UML y 02. MER)

- `01. UML/01. ERS` y `02. ECUD`: documentos Word de requisitos y casos de uso detallados.
- `01. UML/03. DIAGRAMAS`: casos de uso, actividad, secuencia, clases y arquitectura (`.oom`, PowerDesigner).
- `02. MER`: modelos conceptual (`.cdm`), lógico (`.ldm`) y físico (`.pdm`) de las tres bases.
