# TicketPremium FIFA 2026 — Diseño (SOAP .NET, SQL Server en la nube)

Marcillo Jhordy · NRC 36884

## Para qué

Vender boletos del Mundial 2026 integrando tres sistemas independientes por servicios web SOAP, según el
enunciado `Proyecto TicketPremium FIFA2026.docx` y las indicaciones verbales del ingeniero.

## Objetivos

- Tres sistemas separados: Federación de Fútbol, Banco (core y crédito) y TicketPremium (comercializadora).
- Comprar en una sola factura varios partidos y varias localidades, indicando quién ocupa cada asiento.
- Pago en efectivo (12 % de descuento) o crédito directo (lo aprueba el Banco y genera la amortización).
- CRUD con MVC, reporte de ventas por partido, mapa gráfico del estadio y las funciones de los talleres de mashup.
- Clientes de consola, escritorio, web y móvil. Bases en SQL Server en la nube.

## Lo que no se hace

- Impresión o exportación del reporte (el enunciado no lo exige).
- Pagos reales ni otras formas de pago además de efectivo y crédito directo.
- Los clientes no se conectan a ninguna base de datos: solo consumen servicios.

## Restricciones

- Integración por SOAP. El enunciado dice Java; se hace en .NET (decisión propia).
- Los scripts del ingeniero no se modifican; los cambios van en scripts propios (`03. BDD`).
- Claves y cadenas de conexión fuera del repositorio (`03. BDD/.env`, ignorado por git).

## Enfoques considerados

| Enfoque | A favor | En contra |
|---|---|---|
| **A. Tres servidores SOAP; los clientes consumen solo TicketPremium** (elegido) | Cumple la separación; una sola lógica de venta para los cuatro clientes | Más proyectos que levantar |
| B. La web MVC va directo a la base y los demás por SOAP | Menos código en el CRUD | Dos lógicas de venta que se pueden contradecir |
| C. Un solo servidor con tres bases | Más simple de ejecutar | Incumple "dos sistemas diferentes" y la web propia del Banco |

## Sistemas

.NET 10 con CoreWCF, como en TG.2.2.

| Aplicación | Puerto | Base | Responsabilidad |
|---|---|---|---|
| Federación (web, solo SOAP) | 5401 | `FifaDB` | Partidos, localidades, asientos y disponibilidad. Dueña de estos datos. |
| Banco (web, solo SOAP) | 5402 | `BancoDB` | Sujeto de crédito, monto máximo, crédito y amortización. |
| TicketPremium (SOAP) | 5400 | `TicketPremiumDB` | Usuarios, catálogo, facturas, reporte y mapa de ocupación. |
| Web MVC TicketPremium | 5410 | — | Cliente del SOAP de TicketPremium. |

### Servicios de la Federación

- `ListarPartidosDisponibles()` — fecha mayor o igual que la fecha del sistema.
- `ListarLocalidades(codigoPartido)` — solo con disponibilidad mayor que cero.
- `DecrementarDisponibilidad(codigoLocalidad, asientos)` — marca los asientos como vendidos.
- Adicionales: `ListarAsientos(codigoPartido)` y `LiberarAsientos(asientos)` (para deshacer una venta que falló).

La disponibilidad es la cantidad de asientos en estado `LIBRE` de la localidad.

### Servicios del Banco

- `EvaluarCredito(cedula)` — sujeto de crédito (con el motivo si no lo es) y monto máximo.
- `CrearCredito(cedula, monto, plazo)` — valida otra vez, registra el crédito y su tabla.
- `ConsultarAmortizacion(codigoCredito)` y `AnularCredito(codigoCredito)`.

## Reglas

**Fecha del sistema:** 2030-06-24 (tercera fecha del Mundial), configurable en cada servidor. `03. BDD/08_Cambiar_anio.sql` pasa las fechas al año elegido.

**Sujeto de crédito:** cliente del Banco y de TicketPremium, activo, con al menos un depósito en el último mes,
sin crédito activo y, si es hombre, con 25 años o más.

**Monto máximo:** `(promedio de depósitos − promedio de retiros de 3 meses) × 30 % × 6`. Promedios por movimiento.

**Amortización:** cuota fija mensual, 16.5 % anual (tasa del período 16.5 % / 12), plazo de 3 a 18 meses.
Columnas: cuota, valor, interés, capital, saldo. La última cuota ajusta el redondeo. Caso de control:
450 a 6 meses → cuota 78.65.

**Totales:** subtotal = suma de asientos; descuento = 12 % del subtotal solo en efectivo;
IVA 15 % sobre (subtotal − descuento); el crédito se compara y se financia sobre el total con IVA.

## Flujo de compra

1. El usuario inicia sesión y ve los partidos disponibles (TicketPremium los pide a la Federación).
2. Elige asientos de uno o varios partidos y localidades, y escribe quién ocupa cada uno.
3. Elige efectivo o crédito directo (con plazo).
4. TicketPremium pide a la Federación descontar los asientos. Si alguno ya no está libre, no se vende nada.
5. Si es crédito, pide al Banco crear el crédito. Si se rechaza, libera los asientos e informa el motivo.
6. Guarda factura, detalle y ocupantes. Si falla, libera los asientos y anula el crédito.

## Datos que se agregan a TicketPremium

- `Ocupantes` (ya en `04_Ajustes_MARCILLO_JHORDY.sql`): quién se sienta en cada línea de factura.
- `FormasPago` (para su CRUD), `Facturas.CreditoCodigo` y `Facturas.Estado`.
- `Estadios.Latitud` y `Estadios.Longitud` para el mapa.

## Catálogo y sincronización

El CRUD (países, estadios, localidades, partidos, clientes, formas de pago) trabaja sobre `TicketPremiumDB`.
La Federación manda en partidos y disponibilidad: TicketPremium sincroniza equipos, fecha y estadio desde
ella al listar, así que un cambio local en esos tres datos se sobrescribe.

## Clientes

| Función | Web | Escritorio (WPF) | Móvil (MAUI) | Consola |
|---|---|---|---|---|
| Partidos, localidades, compra y factura | sí | sí | sí | sí |
| Mis compras y amortización | sí | sí | sí | sí |
| Mapa del estadio con ocupantes | gráfico | gráfico | gráfico | texto |
| CRUD y reporte de ventas (ADMIN) | sí | sí | no | no |
| Mashups (mapa y rutas, conversión, QR) | sí | sí | sí | en texto |

Usuarios: roles `ADMIN` y `CLIENTE`, claves con BCrypt. El inicio de sesión devuelve un identificador de
sesión que las operaciones exigen.

## Mapa gráfico y caso de demostración

Mauricio Campaña (`mauricio.campana@email.com`, clave en `04_Ajustes_MARCILLO_JHORDY.sql`) compra, por ejemplo,
3 generales y 3 tribunas de cada uno de varios partidos. Por cada partido se ve:

```text
Mauricio Campaña compró · Factura FAC-...
Portugal vs Uzbekistán — NRG Stadium

          [ General Norte ■■■ ]
  [Palco]  ┌──── cancha ────┐  [ Tribuna ■■■ ]
           └────────────────┘
          [ General Sur        ]

General Cabecera Norte (3): A1 ... · A2 ... · A3 ...
Tribuna Lateral (3):        B1 ... · B2 ... · B3 ...
```

Cada asiento muestra su estado (libre o comprado) y, si está comprado, quién lo ocupa, qué cliente lo compró
y en qué factura. Un `CLIENTE` ve los nombres solo de sus compras; `ADMIN` los ve todos.

El enunciado habla también de asientos "reservados": los asientos del carrito se marcan como reservados en
pantalla y se confirman al pagar.

## Mashups (de los talleres anteriores)

- **Mapa y rutas:** OpenStreetMap y OSRM, desde un punto de partida hasta el estadio.
- **Conversión de moneda:** el total en otra moneda (Frankfurter).
- **QR:** confirmación del pago en efectivo. La factura queda `PENDIENTE` hasta confirmarla con su código QR.

## Nube

Amazon RDS SQL Server (`arqg2-sqlserver`) con las tres bases. Los servidores usan un usuario propio de la
aplicación, no el administrador.

## Manejo de errores y pruebas

- Los servicios devuelven un resultado con éxito y mensaje; los clientes muestran el mensaje.
- Pruebas automáticas de las reglas: sujeto de crédito, monto máximo, amortización (caso 450/6) y totales.
- Prueba de punta a punta del caso de Mauricio Campaña en efectivo y en crédito, y de los dos rechazos.

## Decisiones propias a revisar

1. IVA 15 % (es el que muestra la captura de referencia; el enunciado no dice el porcentaje).
2. El descuento se aplica antes del IVA.
3. El QR confirma el pago en efectivo.
4. Un cliente inactivo en el Banco no es sujeto de crédito.
5. CRUD y reporte solo en web y escritorio.
6. Los nombres de los ocupantes ajenos se ocultan a los clientes.
