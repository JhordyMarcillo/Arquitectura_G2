-- Usuario de la aplicacion para Amazon RDS (permisos minimos: el servidor solo lee, inserta y actualiza).
-- Reemplazar <CLAVE_APP> antes de ejecutar; no subir la clave real al repositorio.
CREATE USER IF NOT EXISTS 'eureka_rest'@'%' IDENTIFIED BY '<CLAVE_APP>';
GRANT SELECT, INSERT, UPDATE ON eurekabank.* TO 'eureka_rest'@'%';
FLUSH PRIVILEGES;
