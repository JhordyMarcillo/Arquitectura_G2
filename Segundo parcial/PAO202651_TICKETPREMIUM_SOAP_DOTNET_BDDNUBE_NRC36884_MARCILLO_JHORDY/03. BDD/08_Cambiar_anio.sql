-- Cambia solo el AÑO de las fechas (tercera fecha: 24/06 del año elegido).
-- Se puede ejecutar varias veces; si ya esta en ese año no cambia nada.
SET NOCOUNT ON;
SET XACT_ABORT ON;
DECLARE @anio INT = 2030;
DECLARE @actual DATE = (SELECT FechaHora FROM FifaDB.dbo.PartidosFutbol WHERE Codigo = 'PAR-049');
IF @actual IS NULL THROW 50001, 'No existe el partido PAR-049 en FifaDB.', 1;
DECLARE @n INT = @anio - YEAR(@actual);

IF @n <> 0
BEGIN
    -- Hombres menores de 25: su nacimiento se mueve igual, para que sigan siendo el caso de rechazo del credito.
    DECLARE @jovenes TABLE (Cedula NVARCHAR(20));
    INSERT INTO @jovenes SELECT Cedula FROM BancoDB.dbo.Clientes
        WHERE Genero = 'MASCULINO' AND DATEADD(YEAR, 25, FechaNacimiento) > @actual;

    BEGIN TRANSACTION;
    UPDATE FifaDB.dbo.PartidosFutbol    SET FechaHora       = DATEADD(YEAR, @n, FechaHora);
    UPDATE TicketPremiumDB.dbo.Partidos SET FechaHora       = DATEADD(YEAR, @n, FechaHora);
    UPDATE TicketPremiumDB.dbo.Facturas SET Fecha           = DATEADD(YEAR, @n, Fecha);
    UPDATE BancoDB.dbo.Movimientos      SET Fecha           = DATEADD(YEAR, @n, Fecha);
    UPDATE BancoDB.dbo.Creditos         SET FechaAprobacion = DATEADD(YEAR, @n, FechaAprobacion);
    UPDATE BancoDB.dbo.Amortizaciones   SET FechaPago       = DATEADD(YEAR, @n, FechaPago);
    UPDATE BancoDB.dbo.Clientes         SET FechaNacimiento = DATEADD(YEAR, @n, FechaNacimiento) WHERE Cedula IN (SELECT Cedula FROM @jovenes);
    UPDATE TicketPremiumDB.dbo.Clientes SET FechaNacimiento = DATEADD(YEAR, @n, FechaNacimiento) WHERE Cedula IN (SELECT Cedula FROM @jovenes);
    COMMIT;
END

SELECT MIN(FechaHora) AS PrimerPartido, MAX(FechaHora) AS UltimoPartido FROM FifaDB.dbo.PartidosFutbol;
