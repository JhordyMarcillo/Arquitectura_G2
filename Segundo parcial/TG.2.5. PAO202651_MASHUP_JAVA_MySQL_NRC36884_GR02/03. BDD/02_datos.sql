-- =====================================================================
-- EurekaBank Mashup - GR02
-- Datos de prueba. Son ficticios: no corresponden a personas, cuentas,
-- comercios ni agencias reales.
--
-- Usuarios (contrasena de prueba guardada como hash BCrypt, costo 12):
--   gcaceres, dcepeda, jmarcillo  -> Eureka2026!   (rol CLIENTE)
--   admin                         -> Admin2026!    (rol ADMIN)
-- =====================================================================
USE eurekabank_db;
-- Las fechas de este script estan en hora de Ecuador (UTC-5), igual que la aplicacion
SET time_zone = '-05:00';

-- ---------------------------------------------------------------------
-- Clientes: integrantes del GR02, comercios y el administrador
-- ---------------------------------------------------------------------
INSERT INTO clientes (id_cliente, identificacion, nombre, apellido, correo, telefono) VALUES
(1, '1720000001',    'Germán',        'Cáceres',            'german.caceres@gr02.example',  '0990000001'),
(2, '1720000002',    'David',         'Cepeda',             'david.cepeda@gr02.example',    '0990000002'),
(3, '1720000003',    'Jhordy',        'Marcillo',           'jhordy.marcillo@gr02.example', '0990000003'),
(4, '1799999999001', 'Supermercado',  'Los Andes',          'pagos@losandes.example',       '022345678'),
(5, '1799999999002', 'Farmacia',      'San Rafael',         'pagos@sanrafael.example',      '022345679'),
(6, '1799999999003', 'Comercio',      'Prueba Transacción', 'qr14@prueba.example',          '022345680'),
(7, '1700000000',    'Administrador', 'EurekaBank',         'admin@eurekabank.example',     '022000000'),
(8, '1799999999004', 'Panadería',     'La Espiga',          'pagos@laespiga.example',       '022345681');

INSERT INTO usuarios (id_cliente, username, password_hash, rol, activo) VALUES
(1, 'gcaceres',  '$2a$12$nL.aptTXDq/mqsfzADVk/uHvlxly6x2nQuRAdhIGYxoG3c2p7Pkw6', 'CLIENTE', TRUE),
(2, 'dcepeda',   '$2a$12$nL.aptTXDq/mqsfzADVk/uHvlxly6x2nQuRAdhIGYxoG3c2p7Pkw6', 'CLIENTE', TRUE),
(3, 'jmarcillo', '$2a$12$nL.aptTXDq/mqsfzADVk/uHvlxly6x2nQuRAdhIGYxoG3c2p7Pkw6', 'CLIENTE', TRUE),
(7, 'admin',     '$2a$12$eZCW5gYFp.PvxqmpiWk0T.KbS.uv3OXKAItDGzb.WesCZNWDXhANS', 'ADMIN',   TRUE);

-- ---------------------------------------------------------------------
-- Cuentas
--   1-4 Germán (incluye una en EUR y una INACTIVA para las pruebas CP08 y QR12)
--   7-9 cuentas receptoras de los comercios
--   10  cuenta de la Panaderia La Espiga, sin establecimiento: sirve para
--       registrar un comercio nuevo desde el modulo del administrador (RF11)
--   9   saldo cercano al maximo de DECIMAL(15,2): un credito la desborda y
--       obliga a revertir el debito (prueba QR14 de atomicidad)
-- ---------------------------------------------------------------------
INSERT INTO cuentas (id_cuenta, id_cliente, numero_cuenta, tipo, saldo, moneda, estado) VALUES
(1, 1, '22000010001', 'AHORROS',   2500.00, 'USD', 'ACTIVA'),
(2, 1, '22000010002', 'CORRIENTE',  800.00, 'USD', 'ACTIVA'),
(3, 1, '22000010003', 'AHORROS',   1200.00, 'EUR', 'ACTIVA'),
(4, 1, '22000010004', 'AHORROS',    150.00, 'USD', 'INACTIVA'),
(5, 2, '22000020001', 'AHORROS',   1500.00, 'USD', 'ACTIVA'),
(6, 3, '22000030001', 'AHORROS',    980.00, 'USD', 'ACTIVA'),
(7, 4, '99000012345', 'COMERCIAL', 1000.00, 'USD', 'ACTIVA'),
(8, 5, '99000022345', 'COMERCIAL',  300.00, 'USD', 'ACTIVA'),
(9, 6, '99000032345', 'COMERCIAL', 9999999999990.00, 'USD', 'ACTIVA'),
(10, 8, '99000042345', 'COMERCIAL',   0.00, 'USD', 'ACTIVA');

INSERT INTO movimientos (id_cuenta, tipo, valor, fecha, descripcion, saldo_resultante) VALUES
(1, 'DEPOSITO', 2500.00, '2026-11-02 09:15:00', 'Depósito inicial de apertura', 2500.00),
(2, 'DEPOSITO',  800.00, '2026-11-02 09:20:00', 'Depósito inicial de apertura',  800.00),
(3, 'DEPOSITO', 1200.00, '2026-11-02 09:25:00', 'Depósito inicial de apertura', 1200.00),
(4, 'DEPOSITO',  150.00, '2026-11-02 09:30:00', 'Depósito inicial de apertura',  150.00),
(5, 'DEPOSITO', 1500.00, '2026-11-03 10:00:00', 'Depósito inicial de apertura', 1500.00),
(6, 'DEPOSITO',  980.00, '2026-11-03 10:05:00', 'Depósito inicial de apertura',  980.00),
(7, 'DEPOSITO', 1000.00, '2026-11-04 08:00:00', 'Depósito inicial de apertura', 1000.00),
(8, 'DEPOSITO',  300.00, '2026-11-04 08:05:00', 'Depósito inicial de apertura',  300.00),
(9, 'DEPOSITO', 9999999999990.00, '2026-11-04 08:10:00', 'Saldo de prueba para la transacción QR14', 9999999999990.00);

-- ---------------------------------------------------------------------
-- Establecimientos y codigos QR
-- ---------------------------------------------------------------------
INSERT INTO establecimientos (id_establecimiento, nombre, ruc, direccion, telefono, correo, id_cuenta_receptora, estado) VALUES
(1, 'Supermercado Los Andes', '1799999999001', 'Av. Principal y Calle Central, Sangolquí', '022345678', 'pagos@losandes.example', 7, 'ACTIVO'),
(2, 'Farmacia San Rafael',    '1799999999002', 'Av. Ilaló y Río Santiago, San Rafael',     '022345679', 'pagos@sanrafael.example', 8, 'INACTIVO'),
(3, 'Comercio Prueba Transacción (QR14)', '1799999999003', 'Uso exclusivo de pruebas', '022345680', 'qr14@prueba.example', 9, 'ACTIVO');

INSERT INTO codigos_qr (id_qr, id_establecimiento, token, estado, fecha_expiracion) VALUES
(1, 1, '2d4659ba-0c3e-45e0-b9f5-beedaf72d656', 'ACTIVO',   NULL),                   -- QR01 valido
(2, 1, '04fb8171-89f5-4a61-873e-43de59b655c6', 'ACTIVO',   '2026-11-01 00:00:00'),  -- QR04 expirado
(3, 1, '94e0ab40-0da8-476a-a6f8-3f18aaa6dd97', 'INACTIVO', NULL),                   -- QR03 inactivo
(4, 2, 'c7555a76-f525-4085-83c3-8ef3c9065e1e', 'ACTIVO',   NULL),                   -- QR11 comercio inactivo
(5, 3, '2ae4aefc-9792-4398-b470-e872a25a99c7', 'ACTIVO',   NULL);                   -- QR14 rollback

-- ---------------------------------------------------------------------
-- Agencias (coordenadas aproximadas de sectores reales del Ecuador)
--   AGE008 esta INACTIVA (prueba MAP04)
--   AGE009 tiene una latitud fuera de rango (prueba MAP12)
-- ---------------------------------------------------------------------
INSERT INTO agencias (codigo, nombre, direccion, ciudad, provincia, telefono, correo, latitud, longitud, horario, servicios, estado) VALUES
('AGE001', 'Agencia EurekaBank Centro',   'Centro Histórico, junto a la Plaza Grande', 'Quito',      'Pichincha', '022345678', 'centro@eurekabank.example',  -0.2201640, -78.5123270, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
('AGE002', 'Agencia EurekaBank Norte',    'Av. Amazonas y Naciones Unidas',            'Quito',      'Pichincha', '022345679', 'norte@eurekabank.example',   -0.1518200, -78.4841200, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros, atención al cliente', 'ACTIVA'),
('AGE003', 'Agencia EurekaBank Valle',    'Sector del Valle de Los Chillos',           'Quito',      'Pichincha', '022345680', 'valle@eurekabank.example',   -0.2920000, -78.4590000, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
('AGE004', 'Agencia EurekaBank ESPE',     'Av. General Rumiñahui, junto a la ESPE',   'Sangolquí',  'Pichincha', '022345681', 'espe@eurekabank.example',    -0.3126000, -78.4453000, 'Lunes a viernes 08:30-16:30', 'Cajeros, depósitos, retiros, atención estudiantil', 'ACTIVA'),
('AGE005', 'Agencia EurekaBank Cumbayá',  'Av. Interoceánica, Cumbayá',                'Quito',      'Pichincha', '022345682', 'cumbaya@eurekabank.example', -0.2028000, -78.4316000, 'Lunes a sábado 09:00-14:00',  'Cajeros, depósitos, retiros', 'ACTIVA'),
('AGE006', 'Agencia EurekaBank Guayaquil','Av. 9 de Octubre, centro',                  'Guayaquil',  'Guayas',    '042345683', 'guayaquil@eurekabank.example',-2.1894000, -79.8890000, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
('AGE007', 'Agencia EurekaBank Cuenca',   'Parque Calderón, centro histórico',         'Cuenca',     'Azuay',     '072345684', 'cuenca@eurekabank.example',  -2.8973000, -79.0046000, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros', 'ACTIVA'),
('AGE008', 'Agencia EurekaBank Quitumbe', 'Terminal Quitumbe (cerrada temporalmente)', 'Quito',      'Pichincha', '022345685', 'quitumbe@eurekabank.example',-0.2935000, -78.5470000, 'Cerrada',                     'Sin servicio', 'INACTIVA'),
('AGE009', 'Agencia EurekaBank Ambato',   'Coordenadas pendientes de verificación',    'Ambato',     'Tungurahua','032345686', 'ambato@eurekabank.example',  95.0000000, -78.6200000, 'Lunes a viernes 09:00-17:00', 'Cajeros', 'ACTIVA');
