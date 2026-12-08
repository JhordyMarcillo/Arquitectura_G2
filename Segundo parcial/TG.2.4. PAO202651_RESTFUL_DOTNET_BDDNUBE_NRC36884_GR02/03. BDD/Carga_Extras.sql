/* Datos de prueba de las funciones del Mashup (idempotente). */
USE EUREKABANK;
GO

-- Clientes y cuentas de los comercios
IF NOT EXISTS (SELECT 1 FROM Cliente WHERE chr_cliecodigo = '90001')
    INSERT INTO Cliente VALUES ('90001', 'SUPERMERCADO', 'S.A.', 'LOS ANDES', '90000001', 'Quito', 'Av. Amazonas N36-120', '022555111', 'losandes@comercio.ec');
IF NOT EXISTS (SELECT 1 FROM Cliente WHERE chr_cliecodigo = '90002')
    INSERT INTO Cliente VALUES ('90002', 'SUPERMERCADO', 'S.A.', 'TUMONSTER', '90000002', 'Sangolqui', 'Av. General Enriquez 800', '022555222', 'tumonster@comercio.ec');
IF NOT EXISTS (SELECT 1 FROM Cuenta WHERE chr_cuencodigo = '99000001')
    INSERT INTO Cuenta VALUES ('99000001', '02', '001', '0015', '90001', 0, CAST(GETDATE() AS DATE), 'ACTIVO', 0, '123456');
IF NOT EXISTS (SELECT 1 FROM Cuenta WHERE chr_cuencodigo = '99000002')
    INSERT INTO Cuenta VALUES ('99000002', '01', '001', '0015', '90002', 0, CAST(GETDATE() AS DATE), 'ACTIVO', 0, '123456');
GO

-- Comercios y sus codigos QR
IF NOT EXISTS (SELECT 1 FROM Comercio WHERE chr_comecodigo = 'C001')
    INSERT INTO Comercio VALUES ('C001', 'Supermercado Los Andes', 'Supermercado', '99000001', 'ACTIVO');
IF NOT EXISTS (SELECT 1 FROM Comercio WHERE chr_comecodigo = 'C002')
    INSERT INTO Comercio VALUES ('C002', 'Supermercado TuMonster', 'Supermercado', '99000002', 'ACTIVO');
IF NOT EXISTS (SELECT 1 FROM CodigoQR WHERE chr_comecodigo = 'C001')
    INSERT INTO CodigoQR (chr_qrtoken, chr_comecodigo) VALUES ('a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0', 'C001');
IF NOT EXISTS (SELECT 1 FROM CodigoQR WHERE chr_comecodigo = 'C002')
    INSERT INTO CodigoQR (chr_qrtoken, chr_comecodigo) VALUES ('7c2e9b40-5d13-4f8a-9e6b-1a2b3c4d5e6f', 'C002');
GO

-- Agencias (la de Sangolqui esta inactiva a proposito: no debe aparecer en el mapa)
IF NOT EXISTS (SELECT 1 FROM Agencia)
INSERT INTO Agencia VALUES
 ('AGE001', 'Agencia EurekaBank Centro', 'Centro de Quito', 'Quito', 'Pichincha', '022345678', 'centro@eurekabank.com', -0.2201640, -78.5123270, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros, creditos', 'ACTIVA'),
 ('AGE002', 'Agencia EurekaBank Norte', 'Sector norte de Quito', 'Quito', 'Pichincha', '022345679', 'norte@eurekabank.com', -0.1518200, -78.4841200, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros, atencion al cliente', 'ACTIVA'),
 ('AGE003', 'Agencia EurekaBank Valle', 'Sector del Valle de Los Chillos', 'Quito', 'Pichincha', '022345680', 'valle@eurekabank.com', -0.2920000, -78.4590000, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros, creditos', 'ACTIVA'),
 ('AGE004', 'Agencia EurekaBank Sur', 'Sector Quitumbe', 'Quito', 'Pichincha', '022345681', 'sur@eurekabank.com', -0.2950000, -78.5560000, 'Lunes a sabado 09:00-14:00', 'Cajeros, depositos, retiros', 'ACTIVA'),
 ('AGE005', 'Agencia EurekaBank Cumbaya', 'Parroquia Cumbaya', 'Quito', 'Pichincha', '022345682', 'cumbaya@eurekabank.com', -0.2000000, -78.4310000, 'Lunes a viernes 09:00-18:00', 'Cajeros, creditos, inversiones', 'ACTIVA'),
 ('AGE006', 'Agencia EurekaBank Sangolqui', 'Centro de Sangolqui', 'Sangolqui', 'Pichincha', '022345683', 'sangolqui@eurekabank.com', -0.3310000, -78.4470000, 'Lunes a viernes 09:00-17:00', 'Cajeros, depositos, retiros', 'INACTIVA');
GO
