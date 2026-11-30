CREATE USER 'los_andes_user'@'%' IDENTIFIED BY 'lasnenas';
GRANT SELECT, INSERT, UPDATE, DELETE ON los_andes.* TO 'los_andes_user'@'%';
-- Código de país del teléfono (usuarios y profesores)
ALTER TABLE usuario  ADD COLUMN cod_pais VARCHAR(4) NOT NULL DEFAULT '+54' AFTER nombre_completo;
ALTER TABLE profesor ADD COLUMN cod_pais VARCHAR(4) NOT NULL DEFAULT '+54' AFTER nombre_completo;