-- Datos de carga. Fechas del Mundial en 2030 (tercera fecha: 2030-06-24). Ejecutar despues de DDL/01_Crea_BD.sql
SET NAMES utf8mb4;

USE ticketpremium_db;
INSERT INTO Paises (Codigo,Nombre,Continente) VALUES
('USA', 'Estados Unidos', 'América'),
('MEX', 'México', 'América'),
('CAN', 'Canadá', 'América');

INSERT INTO Estadios (Codigo,Nombre,Ciudad,CapacidadTotal,PaisCodigo) VALUES
('EST-001', 'MetLife Stadium', 'New York/New Jersey', 82500, 'USA'),
('EST-002', 'AT&T Stadium', 'Dallas', 80000, 'USA'),
('EST-003', 'Arrowhead Stadium', 'Kansas City', 76416, 'USA'),
('EST-004', 'NRG Stadium', 'Houston', 72220, 'USA'),
('EST-005', 'Mercedes-Benz Stadium', 'Atlanta', 71000, 'USA'),
('EST-006', 'SoFi Stadium', 'Los Ángeles', 70240, 'USA'),
('EST-007', 'Lincoln Financial Field', 'Philadelphia', 69796, 'USA'),
('EST-008', 'Lumen Field', 'Seattle', 69000, 'USA'),
('EST-009', 'Levi''s Stadium', 'San Francisco Bay Area', 68500, 'USA'),
('EST-010', 'Gillette Stadium', 'Boston', 65878, 'USA'),
('EST-011', 'Hard Rock Stadium', 'Miami', 64767, 'USA'),
('EST-012', 'Estadio Azteca', 'Ciudad de México', 83264, 'MEX'),
('EST-013', 'Estadio BBVA', 'Monterrey', 53500, 'MEX'),
('EST-014', 'Estadio Akron', 'Guadalajara', 49850, 'MEX'),
('EST-015', 'BC Place', 'Vancouver', 54500, 'CAN'),
('EST-016', 'BMO Field', 'Toronto', 45000, 'CAN');

UPDATE Estadios SET Latitud=40.8135, Longitud=-74.0745 WHERE Codigo='EST-001';
UPDATE Estadios SET Latitud=32.7473, Longitud=-97.0945 WHERE Codigo='EST-002';
UPDATE Estadios SET Latitud=39.0489, Longitud=-94.4839 WHERE Codigo='EST-003';
UPDATE Estadios SET Latitud=29.6847, Longitud=-95.4107 WHERE Codigo='EST-004';
UPDATE Estadios SET Latitud=33.7554, Longitud=-84.4009 WHERE Codigo='EST-005';
UPDATE Estadios SET Latitud=33.9535, Longitud=-118.3392 WHERE Codigo='EST-006';
UPDATE Estadios SET Latitud=39.9008, Longitud=-75.1675 WHERE Codigo='EST-007';
UPDATE Estadios SET Latitud=47.5952, Longitud=-122.3316 WHERE Codigo='EST-008';
UPDATE Estadios SET Latitud=37.4033, Longitud=-121.9694 WHERE Codigo='EST-009';
UPDATE Estadios SET Latitud=42.0909, Longitud=-71.2643 WHERE Codigo='EST-010';
UPDATE Estadios SET Latitud=25.9580, Longitud=-80.2389 WHERE Codigo='EST-011';
UPDATE Estadios SET Latitud=19.3029, Longitud=-99.1505 WHERE Codigo='EST-012';
UPDATE Estadios SET Latitud=25.6689, Longitud=-100.2444 WHERE Codigo='EST-013';
UPDATE Estadios SET Latitud=20.6818, Longitud=-103.4627 WHERE Codigo='EST-014';
UPDATE Estadios SET Latitud=49.2768, Longitud=-123.1120 WHERE Codigo='EST-015';
UPDATE Estadios SET Latitud=43.6332, Longitud=-79.4186 WHERE Codigo='EST-016';

INSERT INTO Localidades (Codigo,Descripcion,Capacidad,PrecioBase,EstadioCodigo)
 SELECT CONCAT('L-',SUBSTR(e.Codigo,5),'-',t.n),t.d,FLOOR(e.CapacidadTotal*t.pct),t.precio,e.Codigo FROM Estadios e CROSS JOIN (SELECT 1 n,'Palco VIP Norte' d,0.05 pct,450 precio UNION ALL SELECT 2 n,'Palco VIP Sur' d,0.05 pct,450 precio UNION ALL SELECT 3 n,'Tribuna Lateral' d,0.3 pct,250 precio UNION ALL SELECT 4 n,'General Cabecera Norte' d,0.3 pct,100 precio UNION ALL SELECT 5 n,'General Cabecera Sur' d,0.3 pct,100 precio) t;

INSERT INTO Partidos (Codigo,EquipoLocal,EquipoVisitante,FechaHora,EstadioCodigo) VALUES
('PAR-001', 'México', 'Sudáfrica', '2030-06-11 18:00:00', 'EST-012'),
('PAR-002', 'Corea del Sur', 'Chequia', '2030-06-11 21:00:00', 'EST-014'),
('PAR-003', 'Canadá', 'Bosnia y Herzegovina', '2030-06-12 18:00:00', 'EST-016'),
('PAR-004', 'EE. UU.', 'Paraguay', '2030-06-12 20:00:00', 'EST-006'),
('PAR-005', 'Qatar', 'Suiza', '2030-06-13 14:00:00', 'EST-009'),
('PAR-006', 'Brasil', 'Marruecos', '2030-06-13 17:00:00', 'EST-001'),
('PAR-007', 'Haití', 'Escocia', '2030-06-13 20:00:00', 'EST-010'),
('PAR-008', 'Australia', 'Türkiye', '2030-06-13 23:00:00', 'EST-015'),
('PAR-009', 'Alemania', 'Curazao', '2030-06-14 12:00:00', 'EST-004'),
('PAR-010', 'Países Bajos', 'Japón', '2030-06-14 15:00:00', 'EST-002'),
('PAR-011', 'Costa de Marfil', 'Ecuador', '2030-06-14 18:00:00', 'EST-007'),
('PAR-012', 'Suecia', 'Túnez', '2030-06-14 21:00:00', 'EST-013'),
('PAR-013', 'España', 'Cabo Verde', '2030-06-15 11:00:00', 'EST-005'),
('PAR-014', 'Bélgica', 'Egipto', '2030-06-15 14:00:00', 'EST-008'),
('PAR-015', 'Arabia Saudita', 'Uruguay', '2030-06-15 17:00:00', 'EST-011'),
('PAR-016', 'Irán', 'Nueva Zelanda', '2030-06-15 20:00:00', 'EST-006'),
('PAR-017', 'Francia', 'Senegal', '2030-06-16 14:00:00', 'EST-001'),
('PAR-018', 'Irak', 'Noruega', '2030-06-16 17:00:00', 'EST-010'),
('PAR-019', 'Argentina', 'Argelia', '2030-06-16 20:00:00', 'EST-003'),
('PAR-020', 'Austria', 'Jordania', '2030-06-16 23:00:00', 'EST-009'),
('PAR-021', 'Portugal', 'RD Congo', '2030-06-17 12:00:00', 'EST-004'),
('PAR-022', 'Inglaterra', 'Croacia', '2030-06-17 15:00:00', 'EST-002'),
('PAR-023', 'Ghana', 'Panamá', '2030-06-17 18:00:00', 'EST-016'),
('PAR-024', 'Uzbekistán', 'Colombia', '2030-06-17 21:00:00', 'EST-012'),
('PAR-025', 'Chequia', 'Sudáfrica', '2030-06-18 11:00:00', 'EST-005'),
('PAR-026', 'Suiza', 'Bosnia y Herzegovina', '2030-06-18 14:00:00', 'EST-006'),
('PAR-027', 'Canadá', 'Qatar', '2030-06-18 17:00:00', 'EST-015'),
('PAR-028', 'México', 'Corea del Sur', '2030-06-18 20:00:00', 'EST-014'),
('PAR-029', 'EE. UU.', 'Australia', '2030-06-19 14:00:00', 'EST-008'),
('PAR-030', 'Escocia', 'Marruecos', '2030-06-19 17:00:00', 'EST-010'),
('PAR-031', 'Brasil', 'Haití', '2030-06-19 20:00:00', 'EST-007'),
('PAR-032', 'Türkiye', 'Paraguay', '2030-06-19 23:00:00', 'EST-009'),
('PAR-033', 'Países Bajos', 'Suecia', '2030-06-20 12:00:00', 'EST-004'),
('PAR-034', 'Alemania', 'Costa de Marfil', '2030-06-20 15:00:00', 'EST-016'),
('PAR-035', 'Ecuador', 'Curazao', '2030-06-20 19:00:00', 'EST-003'),
('PAR-036', 'Túnez', 'Japón', '2030-06-20 23:00:00', 'EST-013'),
('PAR-037', 'España', 'Arabia Saudita', '2030-06-21 11:00:00', 'EST-005'),
('PAR-038', 'Bélgica', 'Irán', '2030-06-21 14:00:00', 'EST-006'),
('PAR-039', 'Uruguay', 'Cabo Verde', '2030-06-21 17:00:00', 'EST-011'),
('PAR-040', 'Nueva Zelanda', 'Egipto', '2030-06-21 20:00:00', 'EST-015'),
('PAR-041', 'Argentina', 'Austria', '2030-06-22 12:00:00', 'EST-002'),
('PAR-042', 'Francia', 'Irak', '2030-06-22 17:00:00', 'EST-007'),
('PAR-043', 'Noruega', 'Senegal', '2030-06-22 19:00:00', 'EST-001'),
('PAR-044', 'Jordania', 'Argelia', '2030-06-22 22:00:00', 'EST-009'),
('PAR-045', 'Portugal', 'Uzbekistán', '2030-06-23 12:00:00', 'EST-004'),
('PAR-046', 'Inglaterra', 'Ghana', '2030-06-23 16:00:00', 'EST-010'),
('PAR-047', 'Panamá', 'Croacia', '2030-06-23 18:00:00', 'EST-016'),
('PAR-048', 'Colombia', 'RD Congo', '2030-06-23 21:00:00', 'EST-014'),
('PAR-049', 'Canadá', 'Suiza', '2030-06-24 14:00:00', 'EST-015'),
('PAR-050', 'Bosnia y Herzegovina', 'Qatar', '2030-06-24 14:00:00', 'EST-008'),
('PAR-051', 'Escocia', 'Brasil', '2030-06-24 17:00:00', 'EST-011'),
('PAR-052', 'Marruecos', 'Haití', '2030-06-24 17:00:00', 'EST-005'),
('PAR-053', 'México', 'Chequia', '2030-06-24 20:00:00', 'EST-012'),
('PAR-054', 'Sudáfrica', 'Corea del Sur', '2030-06-24 20:00:00', 'EST-013'),
('PAR-055', 'Ecuador', 'Alemania', '2030-06-25 15:00:00', 'EST-001'),
('PAR-056', 'Curazao', 'Costa de Marfil', '2030-06-25 15:00:00', 'EST-007'),
('PAR-057', 'Japón', 'Suecia', '2030-06-25 18:00:00', 'EST-002'),
('PAR-058', 'Túnez', 'Países Bajos', '2030-06-25 18:00:00', 'EST-003'),
('PAR-059', 'EE. UU.', 'Türkiye', '2030-06-25 21:00:00', 'EST-006'),
('PAR-060', 'Paraguay', 'Australia', '2030-06-25 21:00:00', 'EST-009'),
('PAR-061', 'Noruega', 'Francia', '2030-06-26 14:00:00', 'EST-010'),
('PAR-062', 'Senegal', 'Irak', '2030-06-26 14:00:00', 'EST-016'),
('PAR-063', 'Cabo Verde', 'Arabia Saudita', '2030-06-26 19:00:00', 'EST-004'),
('PAR-064', 'Uruguay', 'España', '2030-06-26 19:00:00', 'EST-014'),
('PAR-065', 'Egipto', 'Irán', '2030-06-26 22:00:00', 'EST-008'),
('PAR-066', 'Nueva Zelanda', 'Bélgica', '2030-06-26 22:00:00', 'EST-015'),
('PAR-067', 'Panamá', 'Inglaterra', '2030-06-27 16:00:00', 'EST-001'),
('PAR-068', 'Croacia', 'Ghana', '2030-06-27 16:00:00', 'EST-007'),
('PAR-069', 'Colombia', 'Portugal', '2030-06-27 18:30:00', 'EST-011'),
('PAR-070', 'RD Congo', 'Uzbekistán', '2030-06-27 18:30:00', 'EST-005'),
('PAR-071', 'Argelia', 'Austria', '2030-06-27 21:00:00', 'EST-003'),
('PAR-072', 'Jordania', 'Argentina', '2030-06-27 21:00:00', 'EST-002'),
('PAR-073', 'Ganador R32 A', 'Ganador R32 B', '2030-06-28 20:00:00', 'EST-009'),
('PAR-074', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-016'),
('PAR-075', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-008'),
('PAR-076', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-014'),
('PAR-077', 'Ganador R32 A', 'Ganador R32 B', '2030-06-28 20:00:00', 'EST-003'),
('PAR-078', 'Ganador R32 A', 'Ganador R32 B', '2030-06-29 20:00:00', 'EST-016'),
('PAR-079', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-004'),
('PAR-080', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-003'),
('PAR-081', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-012'),
('PAR-082', 'Ganador R32 A', 'Ganador R32 B', '2030-06-29 20:00:00', 'EST-003'),
('PAR-083', 'Ganador R32 A', 'Ganador R32 B', '2030-06-29 20:00:00', 'EST-003'),
('PAR-084', 'Ganador R32 A', 'Ganador R32 B', '2030-06-29 20:00:00', 'EST-008'),
('PAR-085', 'Ganador R32 A', 'Ganador R32 B', '2030-06-28 20:00:00', 'EST-001'),
('PAR-086', 'Ganador R32 A', 'Ganador R32 B', '2030-06-29 20:00:00', 'EST-012'),
('PAR-087', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-005'),
('PAR-088', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-009'),
('PAR-089', 'Ganador R16 A', 'Ganador R16 B', '2030-07-06 20:00:00', 'EST-005'),
('PAR-090', 'Ganador R16 A', 'Ganador R16 B', '2030-07-05 20:00:00', 'EST-011'),
('PAR-091', 'Ganador R16 A', 'Ganador R16 B', '2030-07-06 20:00:00', 'EST-008'),
('PAR-092', 'Ganador R16 A', 'Ganador R16 B', '2030-07-05 20:00:00', 'EST-003'),
('PAR-093', 'Ganador R16 A', 'Ganador R16 B', '2030-07-06 20:00:00', 'EST-014'),
('PAR-094', 'Ganador R16 A', 'Ganador R16 B', '2030-07-05 20:00:00', 'EST-010'),
('PAR-095', 'Ganador R16 A', 'Ganador R16 B', '2030-07-07 20:00:00', 'EST-012'),
('PAR-096', 'Ganador R16 A', 'Ganador R16 B', '2030-07-04 20:00:00', 'EST-013'),
('PAR-097', 'Ganador QF A', 'Ganador QF B', '2030-07-09 20:00:00', 'EST-004'),
('PAR-098', 'Ganador QF A', 'Ganador QF B', '2030-07-09 20:00:00', 'EST-011'),
('PAR-099', 'Ganador QF A', 'Ganador QF B', '2030-07-10 20:00:00', 'EST-008'),
('PAR-100', 'Ganador QF A', 'Ganador QF B', '2030-07-10 20:00:00', 'EST-014'),
('PAR-101', 'Ganador SF A', 'Ganador SF B', '2030-07-15 20:00:00', 'EST-005'),
('PAR-102', 'Ganador SF A', 'Ganador SF B', '2030-07-15 20:00:00', 'EST-004'),
('PAR-103', 'Ganador 3RD A', 'Ganador 3RD B', '2030-07-18 20:00:00', 'EST-003'),
('PAR-104', 'Ganador FINAL A', 'Ganador FINAL B', '2030-07-19 20:00:00', 'EST-014');

INSERT INTO Asientos (Codigo,Fila,Numero,Estado,LocalidadCodigo,PartidoCodigo)
 SELECT CONCAT('AS-L-',p.Codigo,'-',z.z,'-',f.f,n.n),f.f,n.n,'LIBRE',CONCAT('L-',SUBSTR(p.EstadioCodigo,5),'-',z.z),p.Codigo
 FROM Partidos p CROSS JOIN (SELECT 1 z UNION ALL SELECT 2 z UNION ALL SELECT 3 z UNION ALL SELECT 4 z UNION ALL SELECT 5 z) z CROSS JOIN (SELECT 'A' f UNION ALL SELECT 'B' f UNION ALL SELECT 'C' f UNION ALL SELECT 'D' f UNION ALL SELECT 'E' f) f CROSS JOIN (SELECT 1 n UNION ALL SELECT 2 n UNION ALL SELECT 3 n UNION ALL SELECT 4 n UNION ALL SELECT 5 n UNION ALL SELECT 6 n UNION ALL SELECT 7 n UNION ALL SELECT 8 n UNION ALL SELECT 9 n UNION ALL SELECT 10 n UNION ALL SELECT 11 n UNION ALL SELECT 12 n UNION ALL SELECT 13 n UNION ALL SELECT 14 n) n WHERE (z.z IN (1,2) AND f.f='A' AND n.n<=10) OR z.z>=3;

INSERT INTO Clientes (Cedula,Nombre,Apellido,FechaNacimiento,Genero,Telefono,Email,PasswordHash,Rol) VALUES
('1712345675', 'Monster', 'Admin', '1990-01-01', 'MASCULINO', '0999999999', 'monster@ticketpremium.com', '$2a$11$XJudBwF4RAtP0jW70kuh5OzheSBTu1M/kZ64v9fZsNa92bV4by.Sm', 'ADMIN'),
('1718765439', 'Maria', 'Garcia', '1985-10-20', 'FEMENINO',  '0997654321', 'maria.garcia@email.com', '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1709876542', 'Carlos', 'Lopez', '1995-03-08', 'MASCULINO', '0981239876', 'carlos.lopez@email.com', '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345683', 'Ana', 'Clienta', '1998-07-22', 'FEMENINO', '0991111111', 'ana@email.com', '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345691', 'Pedro', 'Usuario', '1992-03-15', 'MASCULINO', '0982222222', 'pedro@email.com', '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE');

INSERT INTO Clientes (Cedula,Nombre,Apellido,FechaNacimiento,Genero,Telefono,Email,PasswordHash,Rol) VALUES ('1712345680', 'Pedro', 'Ramirez', '2004-01-10', 'MASCULINO', '0983333333', 'pedro.ramirez@email.com', '', 'CLIENTE');
INSERT INTO Clientes (Cedula,Nombre,Apellido,FechaNacimiento,Genero,Telefono,Email,PasswordHash,Rol) VALUES ('1712345699', 'Mauricio', 'Campaña', '1980-04-12', 'MASCULINO', '0984444444', 'mauricio.campana@email.com', '', 'CLIENTE');
UPDATE Clientes SET PasswordHash='$2a$11$Q0PmKd4sw6Eia7413naceuEZGeiNMKklj9EuzipzPTvQ7tTrvWYNK' WHERE Rol = 'ADMIN';
UPDATE Clientes SET PasswordHash='$2a$11$4zxoJyFhJ3lesWTJshr7fONXL6J7Lnj8D0sObjsoF2tsgXghZ9Aga' WHERE Rol <> 'ADMIN';
UPDATE Clientes SET PasswordHash='$2a$11$RI.cjFyUFKrjIRakPKzGO.UwL3n.DsZGv3FJsVgJ8XPny0OiZsZGO' WHERE Cedula = '1712345699';
UPDATE Clientes SET FechaNacimiento='2008-01-10' WHERE Cedula='1712345680';
INSERT INTO FormasPago VALUES ('EFECTIVO','Efectivo',12),('CREDITO','Crédito Directo',0);

USE fifa_db;
INSERT INTO PartidosFutbol (Codigo,EquipoLocal,EquipoVisitante,FechaHora,EstadioCodigo) VALUES
('PAR-001', 'México', 'Sudáfrica', '2030-06-11 18:00:00', 'EST-012'),
('PAR-002', 'Corea del Sur', 'Chequia', '2030-06-11 21:00:00', 'EST-014'),
('PAR-003', 'Canadá', 'Bosnia y Herzegovina', '2030-06-12 18:00:00', 'EST-016'),
('PAR-004', 'EE. UU.', 'Paraguay', '2030-06-12 20:00:00', 'EST-006'),
('PAR-005', 'Qatar', 'Suiza', '2030-06-13 14:00:00', 'EST-009'),
('PAR-006', 'Brasil', 'Marruecos', '2030-06-13 17:00:00', 'EST-001'),
('PAR-007', 'Haití', 'Escocia', '2030-06-13 20:00:00', 'EST-010'),
('PAR-008', 'Australia', 'Türkiye', '2030-06-13 23:00:00', 'EST-015'),
('PAR-009', 'Alemania', 'Curazao', '2030-06-14 12:00:00', 'EST-004'),
('PAR-010', 'Países Bajos', 'Japón', '2030-06-14 15:00:00', 'EST-002'),
('PAR-011', 'Costa de Marfil', 'Ecuador', '2030-06-14 18:00:00', 'EST-007'),
('PAR-012', 'Suecia', 'Túnez', '2030-06-14 21:00:00', 'EST-013'),
('PAR-013', 'España', 'Cabo Verde', '2030-06-15 11:00:00', 'EST-005'),
('PAR-014', 'Bélgica', 'Egipto', '2030-06-15 14:00:00', 'EST-008'),
('PAR-015', 'Arabia Saudita', 'Uruguay', '2030-06-15 17:00:00', 'EST-011'),
('PAR-016', 'Irán', 'Nueva Zelanda', '2030-06-15 20:00:00', 'EST-006'),
('PAR-017', 'Francia', 'Senegal', '2030-06-16 14:00:00', 'EST-001'),
('PAR-018', 'Irak', 'Noruega', '2030-06-16 17:00:00', 'EST-010'),
('PAR-019', 'Argentina', 'Argelia', '2030-06-16 20:00:00', 'EST-003'),
('PAR-020', 'Austria', 'Jordania', '2030-06-16 23:00:00', 'EST-009'),
('PAR-021', 'Portugal', 'RD Congo', '2030-06-17 12:00:00', 'EST-004'),
('PAR-022', 'Inglaterra', 'Croacia', '2030-06-17 15:00:00', 'EST-002'),
('PAR-023', 'Ghana', 'Panamá', '2030-06-17 18:00:00', 'EST-016'),
('PAR-024', 'Uzbekistán', 'Colombia', '2030-06-17 21:00:00', 'EST-012'),
('PAR-025', 'Chequia', 'Sudáfrica', '2030-06-18 11:00:00', 'EST-005'),
('PAR-026', 'Suiza', 'Bosnia y Herzegovina', '2030-06-18 14:00:00', 'EST-006'),
('PAR-027', 'Canadá', 'Qatar', '2030-06-18 17:00:00', 'EST-015'),
('PAR-028', 'México', 'Corea del Sur', '2030-06-18 20:00:00', 'EST-014'),
('PAR-029', 'EE. UU.', 'Australia', '2030-06-19 14:00:00', 'EST-008'),
('PAR-030', 'Escocia', 'Marruecos', '2030-06-19 17:00:00', 'EST-010'),
('PAR-031', 'Brasil', 'Haití', '2030-06-19 20:00:00', 'EST-007'),
('PAR-032', 'Türkiye', 'Paraguay', '2030-06-19 23:00:00', 'EST-009'),
('PAR-033', 'Países Bajos', 'Suecia', '2030-06-20 12:00:00', 'EST-004'),
('PAR-034', 'Alemania', 'Costa de Marfil', '2030-06-20 15:00:00', 'EST-016'),
('PAR-035', 'Ecuador', 'Curazao', '2030-06-20 19:00:00', 'EST-003'),
('PAR-036', 'Túnez', 'Japón', '2030-06-20 23:00:00', 'EST-013'),
('PAR-037', 'España', 'Arabia Saudita', '2030-06-21 11:00:00', 'EST-005'),
('PAR-038', 'Bélgica', 'Irán', '2030-06-21 14:00:00', 'EST-006'),
('PAR-039', 'Uruguay', 'Cabo Verde', '2030-06-21 17:00:00', 'EST-011'),
('PAR-040', 'Nueva Zelanda', 'Egipto', '2030-06-21 20:00:00', 'EST-015'),
('PAR-041', 'Argentina', 'Austria', '2030-06-22 12:00:00', 'EST-002'),
('PAR-042', 'Francia', 'Irak', '2030-06-22 17:00:00', 'EST-007'),
('PAR-043', 'Noruega', 'Senegal', '2030-06-22 19:00:00', 'EST-001'),
('PAR-044', 'Jordania', 'Argelia', '2030-06-22 22:00:00', 'EST-009'),
('PAR-045', 'Portugal', 'Uzbekistán', '2030-06-23 12:00:00', 'EST-004'),
('PAR-046', 'Inglaterra', 'Ghana', '2030-06-23 16:00:00', 'EST-010'),
('PAR-047', 'Panamá', 'Croacia', '2030-06-23 18:00:00', 'EST-016'),
('PAR-048', 'Colombia', 'RD Congo', '2030-06-23 21:00:00', 'EST-014'),
('PAR-049', 'Canadá', 'Suiza', '2030-06-24 14:00:00', 'EST-015'),
('PAR-050', 'Bosnia y Herzegovina', 'Qatar', '2030-06-24 14:00:00', 'EST-008'),
('PAR-051', 'Escocia', 'Brasil', '2030-06-24 17:00:00', 'EST-011'),
('PAR-052', 'Marruecos', 'Haití', '2030-06-24 17:00:00', 'EST-005'),
('PAR-053', 'México', 'Chequia', '2030-06-24 20:00:00', 'EST-012'),
('PAR-054', 'Sudáfrica', 'Corea del Sur', '2030-06-24 20:00:00', 'EST-013'),
('PAR-055', 'Ecuador', 'Alemania', '2030-06-25 15:00:00', 'EST-001'),
('PAR-056', 'Curazao', 'Costa de Marfil', '2030-06-25 15:00:00', 'EST-007'),
('PAR-057', 'Japón', 'Suecia', '2030-06-25 18:00:00', 'EST-002'),
('PAR-058', 'Túnez', 'Países Bajos', '2030-06-25 18:00:00', 'EST-003'),
('PAR-059', 'EE. UU.', 'Türkiye', '2030-06-25 21:00:00', 'EST-006'),
('PAR-060', 'Paraguay', 'Australia', '2030-06-25 21:00:00', 'EST-009'),
('PAR-061', 'Noruega', 'Francia', '2030-06-26 14:00:00', 'EST-010'),
('PAR-062', 'Senegal', 'Irak', '2030-06-26 14:00:00', 'EST-016'),
('PAR-063', 'Cabo Verde', 'Arabia Saudita', '2030-06-26 19:00:00', 'EST-004'),
('PAR-064', 'Uruguay', 'España', '2030-06-26 19:00:00', 'EST-014'),
('PAR-065', 'Egipto', 'Irán', '2030-06-26 22:00:00', 'EST-008'),
('PAR-066', 'Nueva Zelanda', 'Bélgica', '2030-06-26 22:00:00', 'EST-015'),
('PAR-067', 'Panamá', 'Inglaterra', '2030-06-27 16:00:00', 'EST-001'),
('PAR-068', 'Croacia', 'Ghana', '2030-06-27 16:00:00', 'EST-007'),
('PAR-069', 'Colombia', 'Portugal', '2030-06-27 18:30:00', 'EST-011'),
('PAR-070', 'RD Congo', 'Uzbekistán', '2030-06-27 18:30:00', 'EST-005'),
('PAR-071', 'Argelia', 'Austria', '2030-06-27 21:00:00', 'EST-003'),
('PAR-072', 'Jordania', 'Argentina', '2030-06-27 21:00:00', 'EST-002'),
('PAR-073', 'Ganador R32 A', 'Ganador R32 B', '2030-06-28 20:00:00', 'EST-009'),
('PAR-074', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-016'),
('PAR-075', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-008'),
('PAR-076', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-014'),
('PAR-077', 'Ganador R32 A', 'Ganador R32 B', '2030-06-28 20:00:00', 'EST-003'),
('PAR-078', 'Ganador R32 A', 'Ganador R32 B', '2030-06-29 20:00:00', 'EST-016'),
('PAR-079', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-004'),
('PAR-080', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-003'),
('PAR-081', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-012'),
('PAR-082', 'Ganador R32 A', 'Ganador R32 B', '2030-06-29 20:00:00', 'EST-003'),
('PAR-083', 'Ganador R32 A', 'Ganador R32 B', '2030-06-29 20:00:00', 'EST-003'),
('PAR-084', 'Ganador R32 A', 'Ganador R32 B', '2030-06-29 20:00:00', 'EST-008'),
('PAR-085', 'Ganador R32 A', 'Ganador R32 B', '2030-06-28 20:00:00', 'EST-001'),
('PAR-086', 'Ganador R32 A', 'Ganador R32 B', '2030-06-29 20:00:00', 'EST-012'),
('PAR-087', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-005'),
('PAR-088', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-009'),
('PAR-089', 'Ganador R16 A', 'Ganador R16 B', '2030-07-06 20:00:00', 'EST-005'),
('PAR-090', 'Ganador R16 A', 'Ganador R16 B', '2030-07-05 20:00:00', 'EST-011'),
('PAR-091', 'Ganador R16 A', 'Ganador R16 B', '2030-07-06 20:00:00', 'EST-008'),
('PAR-092', 'Ganador R16 A', 'Ganador R16 B', '2030-07-05 20:00:00', 'EST-003'),
('PAR-093', 'Ganador R16 A', 'Ganador R16 B', '2030-07-06 20:00:00', 'EST-014'),
('PAR-094', 'Ganador R16 A', 'Ganador R16 B', '2030-07-05 20:00:00', 'EST-010'),
('PAR-095', 'Ganador R16 A', 'Ganador R16 B', '2030-07-07 20:00:00', 'EST-012'),
('PAR-096', 'Ganador R16 A', 'Ganador R16 B', '2030-07-04 20:00:00', 'EST-013'),
('PAR-097', 'Ganador QF A', 'Ganador QF B', '2030-07-09 20:00:00', 'EST-004'),
('PAR-098', 'Ganador QF A', 'Ganador QF B', '2030-07-09 20:00:00', 'EST-011'),
('PAR-099', 'Ganador QF A', 'Ganador QF B', '2030-07-10 20:00:00', 'EST-008'),
('PAR-100', 'Ganador QF A', 'Ganador QF B', '2030-07-10 20:00:00', 'EST-014'),
('PAR-101', 'Ganador SF A', 'Ganador SF B', '2030-07-15 20:00:00', 'EST-005'),
('PAR-102', 'Ganador SF A', 'Ganador SF B', '2030-07-15 20:00:00', 'EST-004'),
('PAR-103', 'Ganador 3RD A', 'Ganador 3RD B', '2030-07-18 20:00:00', 'EST-003'),
('PAR-104', 'Ganador FINAL A', 'Ganador FINAL B', '2030-07-19 20:00:00', 'EST-014');

INSERT INTO LocalidadesPartido (Codigo,Descripcion,PartidoCodigo,Capacidad,PrecioBase)
 SELECT CONCAT('L-',p.Codigo,'-',t.n),t.d,p.Codigo,FLOOR(e.CapacidadTotal*t.pct),t.precio FROM PartidosFutbol p JOIN ticketpremium_db.Estadios e ON e.Codigo=p.EstadioCodigo CROSS JOIN (SELECT 1 n,'Palco VIP Norte' d,0.05 pct,450 precio UNION ALL SELECT 2 n,'Palco VIP Sur' d,0.05 pct,450 precio UNION ALL SELECT 3 n,'Tribuna Lateral' d,0.3 pct,250 precio UNION ALL SELECT 4 n,'General Cabecera Norte' d,0.3 pct,100 precio UNION ALL SELECT 5 n,'General Cabecera Sur' d,0.3 pct,100 precio) t;

INSERT INTO Asientos (CodigoAsiento,Fila,Numero,Estado,LocalidadPartidoCodigo)
 SELECT CONCAT('AS-L-',p.Codigo,'-',z.z,'-',f.f,n.n),f.f,n.n,'LIBRE',CONCAT('L-',p.Codigo,'-',z.z)
 FROM PartidosFutbol p CROSS JOIN (SELECT 1 z UNION ALL SELECT 2 z UNION ALL SELECT 3 z UNION ALL SELECT 4 z UNION ALL SELECT 5 z) z CROSS JOIN (SELECT 'A' f UNION ALL SELECT 'B' f UNION ALL SELECT 'C' f UNION ALL SELECT 'D' f UNION ALL SELECT 'E' f) f CROSS JOIN (SELECT 1 n UNION ALL SELECT 2 n UNION ALL SELECT 3 n UNION ALL SELECT 4 n UNION ALL SELECT 5 n UNION ALL SELECT 6 n UNION ALL SELECT 7 n UNION ALL SELECT 8 n UNION ALL SELECT 9 n UNION ALL SELECT 10 n UNION ALL SELECT 11 n UNION ALL SELECT 12 n UNION ALL SELECT 13 n UNION ALL SELECT 14 n) n WHERE (z.z IN (1,2) AND f.f='A' AND n.n<=10) OR z.z>=3;

USE banco_db;
INSERT INTO Clientes (Cedula,Nombre,Apellido,FechaNacimiento,Genero,Estado) VALUES
('1712345678', 'Juan',   'Perez',   '1981-03-15', 'MASCULINO', 'ACTIVO'),
('1712345679', 'Maria',  'Gomez',   '1996-05-20', 'FEMENINO',  'ACTIVO'),
('1712345680', 'Pedro',  'Ramirez', '2004-01-10', 'MASCULINO', 'ACTIVO'),
('1712345681', 'Ana',    'Lopez',   '1998-07-22', 'FEMENINO',  'INACTIVO'),
('1712345682', 'Carlos', 'Ruiz',    '1991-08-05', 'MASCULINO', 'ACTIVO'),
('1718765439', 'Maria',  'Garcia', '1985-10-20', 'FEMENINO',  'ACTIVO'),
('1709876542', 'Carlos', 'Lopez',  '1995-03-08', 'MASCULINO', 'ACTIVO'),
('1712345699', 'Mauricio', 'Campaña', '1980-04-12', 'MASCULINO', 'ACTIVO');
UPDATE Clientes SET FechaNacimiento='2008-01-10' WHERE Cedula='1712345680';
INSERT INTO Cuentas (Numero,ClienteId,Tipo,Saldo) SELECT '22000001',Id,'AHORROS',2400 FROM Clientes WHERE Cedula='1712345678';
INSERT INTO Cuentas (Numero,ClienteId,Tipo,Saldo) SELECT '22000002',Id,'AHORROS',1200 FROM Clientes WHERE Cedula='1712345679';
INSERT INTO Cuentas (Numero,ClienteId,Tipo,Saldo) SELECT '22000003',Id,'AHORROS',1500 FROM Clientes WHERE Cedula='1712345680';
INSERT INTO Cuentas (Numero,ClienteId,Tipo,Saldo) SELECT '22000004',Id,'AHORROS',1500 FROM Clientes WHERE Cedula='1712345681';
INSERT INTO Cuentas (Numero,ClienteId,Tipo,Saldo) SELECT '22000005',Id,'AHORROS',1200 FROM Clientes WHERE Cedula='1712345682';
INSERT INTO Cuentas (Numero,ClienteId,Tipo,Saldo) SELECT '22000006',Id,'AHORROS',3000 FROM Clientes WHERE Cedula='1718765439';
INSERT INTO Cuentas (Numero,ClienteId,Tipo,Saldo) SELECT '22000007',Id,'AHORROS',1950 FROM Clientes WHERE Cedula='1709876542';
INSERT INTO Cuentas (Numero,ClienteId,Tipo,Saldo) SELECT '22000008',Id,'AHORROS',6000 FROM Clientes WHERE Cedula='1712345699';
INSERT INTO Movimientos (CuentaNumero,Tipo,Monto,Fecha) VALUES
('22000001','DEP',1200,'2030-04-05'),
('22000001','DEP',1200,'2030-05-05'),
('22000001','DEP',1200,'2030-06-05'),
('22000001','RET',400,'2030-04-20'),
('22000001','RET',400,'2030-05-20'),
('22000001','RET',400,'2030-06-15'),
('22000002','DEP',900,'2030-04-05'),
('22000002','DEP',900,'2030-05-05'),
('22000002','DEP',900,'2030-06-05'),
('22000002','RET',500,'2030-04-20'),
('22000002','RET',500,'2030-05-20'),
('22000002','RET',500,'2030-06-15'),
('22000003','DEP',800,'2030-04-05'),
('22000003','DEP',800,'2030-05-05'),
('22000003','DEP',800,'2030-06-05'),
('22000003','RET',300,'2030-04-20'),
('22000003','RET',300,'2030-05-20'),
('22000003','RET',300,'2030-06-15'),
('22000004','DEP',700,'2030-03-28'),
('22000004','DEP',700,'2030-04-15'),
('22000004','DEP',700,'2030-05-02'),
('22000004','RET',200,'2030-03-20'),
('22000004','RET',200,'2030-04-20'),
('22000004','RET',200,'2030-05-20'),
('22000005','DEP',1000,'2030-03-28'),
('22000005','DEP',1000,'2030-04-15'),
('22000005','DEP',1000,'2030-05-02'),
('22000005','RET',600,'2030-03-20'),
('22000005','RET',600,'2030-04-20'),
('22000005','RET',600,'2030-05-20'),
('22000006','DEP',1500,'2030-04-05'),
('22000006','DEP',1500,'2030-05-05'),
('22000006','DEP',1500,'2030-06-05'),
('22000006','RET',500,'2030-04-20'),
('22000006','RET',500,'2030-05-20'),
('22000006','RET',500,'2030-06-15'),
('22000007','DEP',1100,'2030-04-05'),
('22000007','DEP',1100,'2030-05-05'),
('22000007','DEP',1100,'2030-06-05'),
('22000007','RET',450,'2030-04-20'),
('22000007','RET',450,'2030-05-20'),
('22000007','RET',450,'2030-06-15'),
('22000008','DEP',3000,'2030-04-05'),
('22000008','DEP',3000,'2030-05-05'),
('22000008','DEP',3000,'2030-06-05'),
('22000008','RET',1000,'2030-04-20'),
('22000008','RET',1000,'2030-05-20'),
('22000008','RET',1000,'2030-06-15');
