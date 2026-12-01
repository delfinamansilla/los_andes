CREATE USER 'los_andes_user'@'%' IDENTIFIED BY 'lasnenas';
GRANT SELECT, INSERT, UPDATE, DELETE ON los_andes.* TO 'los_andes_user'@'%';
-- Código de país del teléfono (usuarios y profesores)
ALTER TABLE usuario  ADD COLUMN cod_pais VARCHAR(4) NOT NULL DEFAULT '+54' AFTER nombre_completo;
ALTER TABLE profesor ADD COLUMN cod_pais VARCHAR(4) NOT NULL DEFAULT '+54' AFTER nombre_completo;
-- DNI del profesor
ALTER TABLE profesor ADD COLUMN dni VARCHAR(8) NULL AFTER nombre_completo;
-- A los profesores que ya existen les asigna un DNI provisorio único (después se puede editar desde "Modificar profesor")
UPDATE profesor SET dni = LPAD(id, 8, '0') WHERE dni IS NULL;
ALTER TABLE profesor MODIFY dni VARCHAR(8) NOT NULL;
ALTER TABLE profesor ADD UNIQUE (dni);
ALTER TABLE salon ADD estado TINYINT(1) NOT NULL DEFAULT 1;