-- 1) La base esta en la nube: nombre e IP del servidor (no es esta PC) y la base interna de Amazon RDS.
SELECT @@SERVERNAME AS servidor, CONNECTIONPROPERTY('local_net_address') AS ip_del_servidor,
       HOST_NAME() AS mi_computadora, SYSDATETIMEOFFSET() AS hora_del_servidor,
       (SELECT name FROM sys.databases WHERE name = 'rdsadmin') AS base_de_amazon_rds;

-- 2) Las compras hechas en las aplicaciones se guardan alla.
SELECT f.Numero, f.Fecha, c.Nombre + ' ' + c.Apellido AS cliente, f.MetodoPago, f.Estado, f.Total
FROM TicketPremiumDB.dbo.Facturas f
JOIN TicketPremiumDB.dbo.Clientes c ON c.Cedula = f.ClienteCedula
OPTION (LOOP JOIN);
