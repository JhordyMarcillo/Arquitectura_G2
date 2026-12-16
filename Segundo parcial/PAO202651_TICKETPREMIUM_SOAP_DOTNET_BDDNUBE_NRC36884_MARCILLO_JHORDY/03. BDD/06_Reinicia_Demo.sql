-- Borra las compras hechas en pruebas y deja los asientos libres (re-ejecutable).
-- Conserva catalogos, clientes, cuentas y el credito activo de ejemplo de Carlos Lopez.
USE TicketPremiumDB;
GO
DELETE FROM dbo.Ocupantes; DELETE FROM dbo.DetallesFactura; DELETE FROM dbo.Facturas;
UPDATE dbo.Asientos SET Estado = 'LIBRE' WHERE Estado <> 'LIBRE';
GO
USE FifaDB;
GO
UPDATE dbo.Asientos SET Estado = 'LIBRE', TimestampReserva = NULL WHERE Estado <> 'LIBRE';
GO
USE BancoDB;
GO
DECLARE @carlos UNIQUEIDENTIFIER = (SELECT Id FROM dbo.Clientes WHERE Cedula = N'1709876542');
DELETE a FROM dbo.Amortizaciones a JOIN dbo.Creditos c ON c.Codigo = a.CreditoCodigo WHERE c.ClienteId <> @carlos;
DELETE FROM dbo.Creditos WHERE ClienteId <> @carlos;
GO
