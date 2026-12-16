-- Borra compras y creditos y libera los asientos (no borra usuarios ni partidos).
USE ticketpremium_db;
DELETE FROM Facturas;
UPDATE Asientos SET Estado='LIBRE' WHERE Estado<>'LIBRE';
USE fifa_db;
UPDATE Asientos SET Estado='LIBRE' WHERE Estado<>'LIBRE';
USE banco_db;
DELETE FROM Amortizaciones;
DELETE FROM Creditos;
