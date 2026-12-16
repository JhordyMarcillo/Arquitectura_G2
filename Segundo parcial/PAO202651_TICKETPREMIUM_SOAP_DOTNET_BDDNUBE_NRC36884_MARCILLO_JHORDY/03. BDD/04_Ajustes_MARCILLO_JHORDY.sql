-- ============================================================
-- Ajustes de Marcillo Jhordy sobre los scripts del ingeniero.
-- Ejecutar despues de los 01, 02 y 03 (DDL y luego DML). Se puede repetir.
--
-- Fecha simulada del sistema: 2030-06-24 (inicio de la tercera fecha); ver 08_Cambiar_anio.sql.
--
-- Usuarios de prueba de TicketPremium:
--   monster@ticketpremium.com (ADMIN)      clave Monster9
--   los demas clientes (salvo Mauricio)    clave Cliente9
--
-- Usuario de la demostracion: mauricio.campana@email.com (clave Monster9)
--
-- Casos de Credito Directo:
--   1712345699 Mauricio Campaña aprobada (maximo 3600.00)
--   1718765439 Maria Garcia   aprobada (maximo 1800.00)
--   1709876542 Carlos Lopez   rechazado: ya tiene un credito activo
--   1712345680 Pedro Ramirez  rechazado: hombre menor de 25
-- ============================================================
USE [FifaDB]
GO
UPDATE dbo.PartidosFutbol SET EquipoLocal = N'Canadá' WHERE EquipoLocal LIKE N'Canad%';
UPDATE dbo.PartidosFutbol SET EquipoLocal = N'Haití' WHERE EquipoLocal LIKE N'Hait%';
UPDATE dbo.PartidosFutbol SET EquipoLocal = N'Panamá' WHERE EquipoLocal LIKE N'Panam%';
UPDATE dbo.PartidosFutbol SET EquipoLocal = N'Bosnia y Herzegovina' WHERE EquipoLocal LIKE N'Bosnia y Herz%';
UPDATE dbo.PartidosFutbol SET EquipoVisitante = N'Canadá' WHERE EquipoVisitante LIKE N'Canad%';
UPDATE dbo.PartidosFutbol SET EquipoVisitante = N'Haití' WHERE EquipoVisitante LIKE N'Hait%';
UPDATE dbo.PartidosFutbol SET EquipoVisitante = N'Panamá' WHERE EquipoVisitante LIKE N'Panam%';
UPDATE dbo.PartidosFutbol SET EquipoVisitante = N'Bosnia y Herzegovina' WHERE EquipoVisitante LIKE N'Bosnia y Herz%';
GO

USE [TicketPremiumDB]
GO
UPDATE dbo.Partidos SET EquipoLocal = N'Canadá' WHERE EquipoLocal LIKE N'Canad%';
UPDATE dbo.Partidos SET EquipoLocal = N'Haití' WHERE EquipoLocal LIKE N'Hait%';
UPDATE dbo.Partidos SET EquipoLocal = N'Panamá' WHERE EquipoLocal LIKE N'Panam%';
UPDATE dbo.Partidos SET EquipoLocal = N'Bosnia y Herzegovina' WHERE EquipoLocal LIKE N'Bosnia y Herz%';
UPDATE dbo.Partidos SET EquipoVisitante = N'Canadá' WHERE EquipoVisitante LIKE N'Canad%';
UPDATE dbo.Partidos SET EquipoVisitante = N'Haití' WHERE EquipoVisitante LIKE N'Hait%';
UPDATE dbo.Partidos SET EquipoVisitante = N'Panamá' WHERE EquipoVisitante LIKE N'Panam%';
UPDATE dbo.Partidos SET EquipoVisitante = N'Bosnia y Herzegovina' WHERE EquipoVisitante LIKE N'Bosnia y Herz%';
GO
-- La Federacion manda: fechas y estadios de la fase eliminatoria
UPDATE dbo.Partidos SET FechaHora = '2026-06-28T20:00:00', EstadioCodigo = N'EST-009' WHERE Codigo = N'PAR-073';
UPDATE dbo.Partidos SET FechaHora = '2026-06-30T20:00:00', EstadioCodigo = N'EST-016' WHERE Codigo = N'PAR-074';
UPDATE dbo.Partidos SET FechaHora = '2026-06-30T20:00:00', EstadioCodigo = N'EST-008' WHERE Codigo = N'PAR-075';
UPDATE dbo.Partidos SET FechaHora = '2026-06-30T20:00:00', EstadioCodigo = N'EST-014' WHERE Codigo = N'PAR-076';
UPDATE dbo.Partidos SET FechaHora = '2026-06-28T20:00:00', EstadioCodigo = N'EST-003' WHERE Codigo = N'PAR-077';
UPDATE dbo.Partidos SET FechaHora = '2026-06-29T20:00:00', EstadioCodigo = N'EST-016' WHERE Codigo = N'PAR-078';
UPDATE dbo.Partidos SET FechaHora = '2026-06-30T20:00:00', EstadioCodigo = N'EST-004' WHERE Codigo = N'PAR-079';
UPDATE dbo.Partidos SET FechaHora = '2026-06-30T20:00:00', EstadioCodigo = N'EST-003' WHERE Codigo = N'PAR-080';
UPDATE dbo.Partidos SET FechaHora = '2026-06-30T20:00:00', EstadioCodigo = N'EST-012' WHERE Codigo = N'PAR-081';
UPDATE dbo.Partidos SET FechaHora = '2026-06-29T20:00:00', EstadioCodigo = N'EST-003' WHERE Codigo = N'PAR-082';
UPDATE dbo.Partidos SET FechaHora = '2026-06-29T20:00:00', EstadioCodigo = N'EST-003' WHERE Codigo = N'PAR-083';
UPDATE dbo.Partidos SET FechaHora = '2026-06-29T20:00:00', EstadioCodigo = N'EST-008' WHERE Codigo = N'PAR-084';
UPDATE dbo.Partidos SET FechaHora = '2026-06-28T20:00:00', EstadioCodigo = N'EST-001' WHERE Codigo = N'PAR-085';
UPDATE dbo.Partidos SET FechaHora = '2026-06-29T20:00:00', EstadioCodigo = N'EST-012' WHERE Codigo = N'PAR-086';
UPDATE dbo.Partidos SET FechaHora = '2026-06-30T20:00:00', EstadioCodigo = N'EST-005' WHERE Codigo = N'PAR-087';
UPDATE dbo.Partidos SET FechaHora = '2026-06-30T20:00:00', EstadioCodigo = N'EST-009' WHERE Codigo = N'PAR-088';
UPDATE dbo.Partidos SET FechaHora = '2026-07-06T20:00:00', EstadioCodigo = N'EST-005' WHERE Codigo = N'PAR-089';
UPDATE dbo.Partidos SET FechaHora = '2026-07-05T20:00:00', EstadioCodigo = N'EST-011' WHERE Codigo = N'PAR-090';
UPDATE dbo.Partidos SET FechaHora = '2026-07-06T20:00:00', EstadioCodigo = N'EST-008' WHERE Codigo = N'PAR-091';
UPDATE dbo.Partidos SET FechaHora = '2026-07-05T20:00:00', EstadioCodigo = N'EST-003' WHERE Codigo = N'PAR-092';
UPDATE dbo.Partidos SET FechaHora = '2026-07-06T20:00:00', EstadioCodigo = N'EST-014' WHERE Codigo = N'PAR-093';
UPDATE dbo.Partidos SET FechaHora = '2026-07-05T20:00:00', EstadioCodigo = N'EST-010' WHERE Codigo = N'PAR-094';
UPDATE dbo.Partidos SET FechaHora = '2026-07-07T20:00:00', EstadioCodigo = N'EST-012' WHERE Codigo = N'PAR-095';
UPDATE dbo.Partidos SET FechaHora = '2026-07-04T20:00:00', EstadioCodigo = N'EST-013' WHERE Codigo = N'PAR-096';
UPDATE dbo.Partidos SET FechaHora = '2026-07-09T20:00:00', EstadioCodigo = N'EST-004' WHERE Codigo = N'PAR-097';
UPDATE dbo.Partidos SET FechaHora = '2026-07-09T20:00:00', EstadioCodigo = N'EST-011' WHERE Codigo = N'PAR-098';
UPDATE dbo.Partidos SET FechaHora = '2026-07-10T20:00:00', EstadioCodigo = N'EST-008' WHERE Codigo = N'PAR-099';
UPDATE dbo.Partidos SET FechaHora = '2026-07-10T20:00:00', EstadioCodigo = N'EST-014' WHERE Codigo = N'PAR-100';
UPDATE dbo.Partidos SET FechaHora = '2026-07-15T20:00:00', EstadioCodigo = N'EST-005' WHERE Codigo = N'PAR-101';
UPDATE dbo.Partidos SET FechaHora = '2026-07-15T20:00:00', EstadioCodigo = N'EST-004' WHERE Codigo = N'PAR-102';
UPDATE dbo.Partidos SET FechaHora = '2026-07-18T20:00:00', EstadioCodigo = N'EST-003' WHERE Codigo = N'PAR-103';
UPDATE dbo.Partidos SET FechaHora = '2026-07-19T20:00:00', EstadioCodigo = N'EST-014' WHERE Codigo = N'PAR-104';
GO
-- cada asiento pasa a la localidad del estadio correcto
UPDATE a SET LocalidadCodigo = N'L-' + RIGHT(p.EstadioCodigo, 3) + N'-' + SUBSTRING(a.Codigo, 14, 1)
FROM dbo.Asientos a JOIN dbo.Partidos p ON p.Codigo = a.PartidoCodigo;
GO
-- Quien se sienta en cada asiento facturado
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'Ocupantes')
CREATE TABLE dbo.Ocupantes (
    DetalleFacturaId INT NOT NULL,
    Documento        NVARCHAR(20)  NOT NULL,
    Nombre           NVARCHAR(100) NOT NULL,
    Apellido         NVARCHAR(100) NOT NULL,
    CONSTRAINT PK_Ocupantes PRIMARY KEY (DetalleFacturaId),
    CONSTRAINT FK_Ocupantes_Detalle FOREIGN KEY (DetalleFacturaId) REFERENCES dbo.DetallesFactura (Id) ON DELETE CASCADE
);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.Clientes WHERE Cedula = N'1712345680')
INSERT INTO dbo.Clientes (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Telefono, Email, PasswordHash, Rol)
VALUES (N'1712345680', N'Pedro', N'Ramirez', '2004-01-10', N'MASCULINO', N'0983333333', N'pedro.ramirez@email.com', N'', N'CLIENTE');
IF NOT EXISTS (SELECT 1 FROM dbo.Clientes WHERE Cedula = N'1712345699')
INSERT INTO dbo.Clientes (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Telefono, Email, PasswordHash, Rol)
VALUES (N'1712345699', N'Mauricio', N'Campaña', '1980-04-12', N'MASCULINO', N'0984444444', N'mauricio.campana@email.com', N'', N'CLIENTE');
UPDATE dbo.Clientes SET PasswordHash = N'$2a$11$Q0PmKd4sw6Eia7413naceuEZGeiNMKklj9EuzipzPTvQ7tTrvWYNK' WHERE Rol = N'ADMIN';
UPDATE dbo.Clientes SET PasswordHash = N'$2a$11$4zxoJyFhJ3lesWTJshr7fONXL6J7Lnj8D0sObjsoF2tsgXghZ9Aga' WHERE Rol <> N'ADMIN';
UPDATE dbo.Clientes SET PasswordHash = N'$2a$11$RI.cjFyUFKrjIRakPKzGO.UwL3n.DsZGv3FJsVgJ8XPny0OiZsZGO' WHERE Cedula = N'1712345699';
GO

USE [BancoDB]
GO
-- Columnas de la tabla de amortizacion (como en el primer parcial)
IF COL_LENGTH('dbo.Amortizaciones', 'InteresPagado') IS NULL
ALTER TABLE dbo.Amortizaciones ADD
    InteresPagado DECIMAL(18,2) NOT NULL DEFAULT 0,
    CapitalPagado DECIMAL(18,2) NOT NULL DEFAULT 0,
    Saldo         DECIMAL(18,2) NOT NULL DEFAULT 0;
GO
INSERT INTO dbo.Clientes (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Estado)
SELECT v.* FROM (VALUES
    (N'1718765439', N'Maria',  N'Garcia', '1985-10-20', N'FEMENINO',  N'ACTIVO'),
    (N'1709876542', N'Carlos', N'Lopez',  '1995-03-08', N'MASCULINO', N'ACTIVO'),
    (N'1712345699', N'Mauricio', N'Campaña', '1980-04-12', N'MASCULINO', N'ACTIVO')
) v (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Estado)
WHERE NOT EXISTS (SELECT 1 FROM dbo.Clientes c WHERE c.Cedula = v.Cedula);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.Cuentas)
BEGIN
INSERT INTO dbo.Cuentas (Numero, ClienteId, Tipo, Saldo) SELECT N'22000001', Id, N'AHORROS', 2400 FROM dbo.Clientes WHERE Cedula = N'1712345678';
INSERT INTO dbo.Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
(N'22000001', N'DEP', 1200, '2026-04-05'),
(N'22000001', N'DEP', 1200, '2026-05-05'),
(N'22000001', N'DEP', 1200, '2026-06-05'),
(N'22000001', N'RET', 400, '2026-04-20'),
(N'22000001', N'RET', 400, '2026-05-20'),
(N'22000001', N'RET', 400, '2026-06-15');
INSERT INTO dbo.Cuentas (Numero, ClienteId, Tipo, Saldo) SELECT N'22000002', Id, N'AHORROS', 1200 FROM dbo.Clientes WHERE Cedula = N'1712345679';
INSERT INTO dbo.Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
(N'22000002', N'DEP', 900, '2026-04-05'),
(N'22000002', N'DEP', 900, '2026-05-05'),
(N'22000002', N'DEP', 900, '2026-06-05'),
(N'22000002', N'RET', 500, '2026-04-20'),
(N'22000002', N'RET', 500, '2026-05-20'),
(N'22000002', N'RET', 500, '2026-06-15');
INSERT INTO dbo.Cuentas (Numero, ClienteId, Tipo, Saldo) SELECT N'22000003', Id, N'AHORROS', 1500 FROM dbo.Clientes WHERE Cedula = N'1712345680';
INSERT INTO dbo.Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
(N'22000003', N'DEP', 800, '2026-04-05'),
(N'22000003', N'DEP', 800, '2026-05-05'),
(N'22000003', N'DEP', 800, '2026-06-05'),
(N'22000003', N'RET', 300, '2026-04-20'),
(N'22000003', N'RET', 300, '2026-05-20'),
(N'22000003', N'RET', 300, '2026-06-15');
INSERT INTO dbo.Cuentas (Numero, ClienteId, Tipo, Saldo) SELECT N'22000004', Id, N'AHORROS', 1500 FROM dbo.Clientes WHERE Cedula = N'1712345681';
INSERT INTO dbo.Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
(N'22000004', N'DEP', 700, '2026-03-28'),
(N'22000004', N'DEP', 700, '2026-04-15'),
(N'22000004', N'DEP', 700, '2026-05-02'),
(N'22000004', N'RET', 200, '2026-03-20'),
(N'22000004', N'RET', 200, '2026-04-20'),
(N'22000004', N'RET', 200, '2026-05-20');
INSERT INTO dbo.Cuentas (Numero, ClienteId, Tipo, Saldo) SELECT N'22000005', Id, N'AHORROS', 1200 FROM dbo.Clientes WHERE Cedula = N'1712345682';
INSERT INTO dbo.Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
(N'22000005', N'DEP', 1000, '2026-03-28'),
(N'22000005', N'DEP', 1000, '2026-04-15'),
(N'22000005', N'DEP', 1000, '2026-05-02'),
(N'22000005', N'RET', 600, '2026-03-20'),
(N'22000005', N'RET', 600, '2026-04-20'),
(N'22000005', N'RET', 600, '2026-05-20');
INSERT INTO dbo.Cuentas (Numero, ClienteId, Tipo, Saldo) SELECT N'22000006', Id, N'AHORROS', 3000 FROM dbo.Clientes WHERE Cedula = N'1718765439';
INSERT INTO dbo.Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
(N'22000006', N'DEP', 1500, '2026-04-05'),
(N'22000006', N'DEP', 1500, '2026-05-05'),
(N'22000006', N'DEP', 1500, '2026-06-05'),
(N'22000006', N'RET', 500, '2026-04-20'),
(N'22000006', N'RET', 500, '2026-05-20'),
(N'22000006', N'RET', 500, '2026-06-15');
INSERT INTO dbo.Cuentas (Numero, ClienteId, Tipo, Saldo) SELECT N'22000007', Id, N'AHORROS', 1950 FROM dbo.Clientes WHERE Cedula = N'1709876542';
INSERT INTO dbo.Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
(N'22000007', N'DEP', 1100, '2026-04-05'),
(N'22000007', N'DEP', 1100, '2026-05-05'),
(N'22000007', N'DEP', 1100, '2026-06-05'),
(N'22000007', N'RET', 450, '2026-04-20'),
(N'22000007', N'RET', 450, '2026-05-20'),
(N'22000007', N'RET', 450, '2026-06-15');
INSERT INTO dbo.Cuentas (Numero, ClienteId, Tipo, Saldo) SELECT N'22000008', Id, N'AHORROS', 6000 FROM dbo.Clientes WHERE Cedula = N'1712345699';
INSERT INTO dbo.Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
(N'22000008', N'DEP', 3000, '2026-04-05'),
(N'22000008', N'DEP', 3000, '2026-05-05'),
(N'22000008', N'DEP', 3000, '2026-06-05'),
(N'22000008', N'RET', 1000, '2026-04-20'),
(N'22000008', N'RET', 1000, '2026-05-20'),
(N'22000008', N'RET', 1000, '2026-06-15');
END
GO
IF NOT EXISTS (SELECT 1 FROM dbo.Creditos)
BEGIN
DECLARE @credito INT;
INSERT INTO dbo.Creditos (ClienteId, Monto, PlazoMeses, TasaAnual, FechaAprobacion, Estado)
SELECT Id, 300.00, 6, 16.50, '2026-05-10', N'ACTIVO' FROM dbo.Clientes WHERE Cedula = N'1709876542';
SET @credito = SCOPE_IDENTITY();
INSERT INTO dbo.Amortizaciones (CreditoCodigo, NumeroCuota, ValorCuota, InteresPagado, CapitalPagado, Saldo, FechaPago) VALUES
(@credito, 1, 52.43, 4.12, 48.31, 251.69, '2026-06-10'),
(@credito, 2, 52.43, 3.46, 48.97, 202.72, '2026-07-10'),
(@credito, 3, 52.43, 2.79, 49.64, 153.08, '2026-08-10'),
(@credito, 4, 52.43, 2.10, 50.33, 102.75, '2026-09-10'),
(@credito, 5, 52.43, 1.41, 51.02, 51.73, '2026-10-10'),
(@credito, 6, 52.44, 0.71, 51.73, 0.00, '2026-11-10');
END
GO
PRINT 'Ajustes Marcillo Jhordy aplicados.';
GO
