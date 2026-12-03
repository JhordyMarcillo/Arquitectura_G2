-- =====================================================================
-- Usuario propio de la aplicación con permisos limitados
-- (no se usa el usuario administrador de RDS desde el código Java).
-- Reemplace <CLAVE_APP> por una contraseña robusta antes de ejecutarlo.
-- =====================================================================
CREATE USER IF NOT EXISTS 'eureka_app'@'%' IDENTIFIED BY '<CLAVE_APP>';
GRANT SELECT, INSERT, UPDATE ON eurekabank_db.* TO 'eureka_app'@'%';
FLUSH PRIVILEGES;
