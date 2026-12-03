-- Semana 13: constantes y roles de usuarios
-- Script para correr manualmente en Workbench, en este orden y sobre la base techshop.
-- Es seguro correrlo mas de una vez (no duplica ni pisa datos).

use techshop;

-- 1. Tabla de constantes de la aplicacion (ya existe si se corrio creaTablas.sql)
CREATE TABLE IF NOT EXISTS constante (
    id_constante INT AUTO_INCREMENT NOT NULL,
    atributo VARCHAR(25) NOT NULL,
    valor VARCHAR(150) NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_constante),
    UNIQUE (atributo))
    ENGINE = InnoDB;

-- 2. Tabla intermedia usuario_rol (un usuario puede tener varios roles, ya existe si se corrio creaTablas.sql)
CREATE TABLE IF NOT EXISTS usuario_rol (
  id_usuario int not null,
  id_rol INT NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_usuario,id_rol),
  foreign key fk_usuarioRol_usuario (id_usuario) references usuario(id_usuario),
  foreign key fk_usuarioRol_rol (id_rol) references rol(id_rol))
  ENGINE = InnoDB;

-- 3. Constante que usa el correo de activacion (RegistroService). INSERT IGNORE no pisa el valor si ya existe.
--    Cambie el valor por la direccion real del servidor, con el esquema (http://... o https://...).
INSERT IGNORE INTO constante (atributo, valor) VALUES ('servidor.http', 'http://localhost:8080');

-- 4. Migracion de roles: el modelo de roles ya vive en usuario_rol, la tabla usuario no tiene una columna rol que migrar.
--    Solo se asigna el rol USER a los usuarios que hoy no tienen ningun rol, para que puedan seguir iniciando sesion y facturando.
INSERT INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol
FROM usuario u
JOIN rol r ON r.rol = 'USER'
WHERE NOT EXISTS (SELECT 1 FROM usuario_rol ur WHERE ur.id_usuario = u.id_usuario);

-- 5. Correccion de la ruta de seguridad: el controller es /usuario_rol y la regla decia /usuario_role,
--    por eso /usuario_rol/** quedaba abierto a cualquier usuario autenticado.
UPDATE ruta SET ruta = '/usuario_rol/**' WHERE ruta = '/usuario_role/**';

INSERT INTO ruta (ruta, id_rol)
SELECT '/usuario_rol/**', r.id_rol
FROM rol r
WHERE r.rol = 'ADMIN'
  AND NOT EXISTS (SELECT 1 FROM ruta WHERE ruta = '/usuario_rol/**');

-- Las reglas de ruta se leen al arrancar la aplicacion: reinicie la aplicacion despues de correr este script.
