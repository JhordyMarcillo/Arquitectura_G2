-- Columnas y tabla que necesita la aplicacion (ejecutar despues de 04). Se puede repetir.
USE [TicketPremiumDB]
GO
IF COL_LENGTH('dbo.Facturas','Estado') IS NULL
    ALTER TABLE dbo.Facturas ADD Estado NVARCHAR(20) NOT NULL DEFAULT 'PAGADA', CreditoCodigo INT NULL, CodigoQr NVARCHAR(60) NULL;
IF COL_LENGTH('dbo.Estadios','Latitud') IS NULL
    ALTER TABLE dbo.Estadios ADD Latitud DECIMAL(9,6) NULL, Longitud DECIMAL(9,6) NULL;
IF OBJECT_ID('dbo.FormasPago') IS NULL
    CREATE TABLE dbo.FormasPago (Codigo NVARCHAR(30) NOT NULL PRIMARY KEY, Nombre NVARCHAR(100) NOT NULL, DescuentoPct DECIMAL(5,2) NOT NULL);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.FormasPago)
    INSERT INTO dbo.FormasPago VALUES (N'EFECTIVO', N'Efectivo', 12), (N'CREDITO', N'Crédito Directo', 0);
UPDATE e SET Latitud = v.lat, Longitud = v.lon FROM dbo.Estadios e JOIN (VALUES
 ('EST-001',40.8135,-74.0745),('EST-002',32.7473,-97.0945),('EST-003',39.0489,-94.4839),('EST-004',29.6847,-95.4107),
 ('EST-005',33.7554,-84.4009),('EST-006',33.9535,-118.3392),('EST-007',39.9008,-75.1675),('EST-008',47.5952,-122.3316),
 ('EST-009',37.4033,-121.9694),('EST-010',42.0909,-71.2643),('EST-011',25.9580,-80.2389),('EST-012',19.3029,-99.1505),
 ('EST-013',25.6689,-100.2444),('EST-014',20.6818,-103.4627),('EST-015',49.2768,-123.1120),('EST-016',43.6332,-79.4186)
) v(cod,lat,lon) ON v.cod = e.Codigo;
GO
