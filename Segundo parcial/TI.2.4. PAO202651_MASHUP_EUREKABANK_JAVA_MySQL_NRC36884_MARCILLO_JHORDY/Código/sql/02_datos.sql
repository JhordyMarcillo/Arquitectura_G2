-- =====================================================================
-- Mashup Web EurekaBank: datos de prueba
-- Usuarios de prueba (contraseña: Eureka2026!)  ->  jperez, mlopez
-- Los hashes son BCrypt reales (costo 12) generados con jBCrypt.
-- =====================================================================
USE eurekabank_db;

-- ---------------- Parte 1: clientes, usuarios, cuentas ----------------
INSERT INTO clientes (id_cliente, identificacion, nombre, apellido, correo, telefono) VALUES
 (1, '1712345678', 'Juan',  'Pérez', 'juan.perez@eurekabank.example',  '0991234567'),
 (2, '1723456789', 'María', 'López', 'maria.lopez@eurekabank.example', '0987654321'),
 -- Titulares comerciales (Parte 2): reciben los pagos QR
 (3, '1799999999001', 'Supermercado', 'Los Andes', 'pagos@losandes.example',  '022345678'),
 (4, '1791234567001', 'Supermercado', 'TuMonster', 'pagos@tumonster.example', '022998877');

INSERT INTO usuarios (id_cliente, username, password_hash, rol) VALUES
 (1, 'jperez', '$2a$12$KE71GPraBP5FeCg4C9UlQumf8Lvg479tL6XgpnTQsOsGTy0nqeJKG', 'CLIENTE'),
 (2, 'mlopez', '$2a$12$YunwDR1eEnx2QvsNxiqs3efkMuWfiTa2e7/VuWTqkCcI14FZPpyy.', 'CLIENTE');

INSERT INTO cuentas (id_cuenta, id_cliente, numero_cuenta, tipo, saldo, moneda, estado) VALUES
 (1, 1, '22000012345', 'AHORROS',   2500.00, 'USD', 'ACTIVA'),
 (2, 1, '22000067890', 'CORRIENTE',  800.00, 'USD', 'ACTIVA'),
 (3, 2, '22000011111', 'AHORROS',   1200.00, 'USD', 'ACTIVA'),
 (4, 2, '22000022222', 'AHORROS',      0.00, 'USD', 'INACTIVA'),
 (5, 3, '99000012345', 'COMERCIAL',    0.00, 'USD', 'ACTIVA'),
 (6, 4, '99000067890', 'COMERCIAL',    0.00, 'USD', 'ACTIVA');

INSERT INTO movimientos (id_cuenta, tipo, valor, descripcion, saldo_resultante) VALUES
 (1, 'DEPOSITO', 2500.00, 'Depósito inicial de prueba', 2500.00),
 (2, 'DEPOSITO',  800.00, 'Depósito inicial de prueba',  800.00),
 (3, 'DEPOSITO', 1200.00, 'Depósito inicial de prueba', 1200.00);

-- ---------------- Parte 2: establecimientos y códigos QR ----------------
INSERT INTO establecimientos (id_establecimiento, nombre, ruc, direccion, telefono, correo, id_cuenta_receptora) VALUES
 (1, 'Supermercado Los Andes', '1799999999001', 'Av. Principal y Calle Central', '022345678', 'pagos@losandes.example', 5),
 (2, 'Supermercado TuMonster', '1791234567001', 'Av. Amazonas y Naciones Unidas', '022998877', 'pagos@tumonster.example', 6);

INSERT INTO codigos_qr (id_qr, id_establecimiento, token, estado) VALUES
 (1, 1, 'a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0', 'ACTIVO'),
 (2, 2, '7c2e9b40-5d13-4f8a-9e6b-1a2b3c4d5e6f', 'ACTIVO');

-- ---------------- Parte 3: agencias (datos ilustrativos) ----------------
INSERT INTO agencias (codigo, nombre, direccion, ciudad, provincia, telefono, correo, latitud, longitud, horario, servicios, estado) VALUES
 ('AGE001', 'Agencia EurekaBank Centro', 'Centro de Quito', 'Quito', 'Pichincha', '022345678', 'centro@eurekabank.com',
   -0.2201640, -78.5123270, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
 ('AGE002', 'Agencia EurekaBank Norte', 'Sector norte de Quito', 'Quito', 'Pichincha', '022345679', 'norte@eurekabank.com',
   -0.1518200, -78.4841200, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros, atención al cliente', 'ACTIVA'),
 ('AGE003', 'Agencia EurekaBank Valle', 'Sector del Valle de Los Chillos', 'Quito', 'Pichincha', '022345680', 'valle@eurekabank.com',
   -0.2920000, -78.4590000, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
 ('AGE004', 'Agencia EurekaBank Sur', 'Sector Quitumbe', 'Quito', 'Pichincha', '022345681', 'sur@eurekabank.com',
   -0.2950000, -78.5560000, 'Lunes a sábado 09:00-14:00', 'Cajeros, depósitos, retiros', 'ACTIVA'),
 ('AGE005', 'Agencia EurekaBank Cumbayá', 'Parroquia Cumbayá', 'Quito', 'Pichincha', '022345682', 'cumbaya@eurekabank.com',
   -0.2000000, -78.4310000, 'Lunes a viernes 09:00-18:00', 'Cajeros, créditos, inversiones', 'ACTIVA'),
 ('AGE006', 'Agencia EurekaBank Sangolquí', 'Centro de Sangolquí', 'Sangolquí', 'Pichincha', '022345683', 'sangolqui@eurekabank.com',
   -0.3310000, -78.4470000, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros', 'INACTIVA');
