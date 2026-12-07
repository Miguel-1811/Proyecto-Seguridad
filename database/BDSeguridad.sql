CREATE DATABASE votacion;
USE votacion;

CREATE TABLE usuario(
  id_usuario INT auto_increment primary key,
  usuario VARCHAR(16) not null,
  correo VARCHAR(100) not null,
  clave_hash VARCHAR(60) NOT NULL,
  fecha_registro timestamp default current_timestamp
);

ALTER TABLE usuario
ADD COLUMN rol ENUM('ADMINISTRADOR', 'VOTANTE')
NOT NULL DEFAULT 'VOTANTE';

ALTER TABLE usuario
ADD COLUMN intentos_fallidos INT NOT NULL DEFAULT 0,
ADD COLUMN bloqueo_hasta DATETIME NULL DEFAULT NULL;

CREATE TABLE elecciones(
   id_eleccion INT auto_increment PRIMARY KEY,
   nombre VARCHAR(100) NOT NULL,
   descripcion TEXT,
   fecha_inicio DATETIME,
   fecha_fin DATETIME,
   estado ENUM(
     'BORRADOR',
     'ABIERTA',
     'CERRADA',
     'PUBLICADA'
     ) NOT NULL DEFAULT 'BORRADOR'
);

CREATE TABLE candidatos(
   id_candidato int auto_increment primary key,
   eleccion_id int not null,
   nombre varchar(100) not null,
   descripcion TEXT,
   unique(id_candidato, eleccion_id),
   foreign key (eleccion_id) references elecciones(id_eleccion)
);

CREATE TABLE padron(
   id_padron int auto_increment primary key,
   usuario_id int not null,
   eleccion_id int not null,
   voto_emitido boolean not null default false,
   unique(usuario_id, eleccion_id),
   foreign key (usuario_id) references usuario(id_usuario),
   foreign key (eleccion_id) references elecciones(id_eleccion)
);

CREATE TABLE votos(
   id_voto bigint auto_increment primary key,
   eleccion_id int not null,
   candidato_id int not null,
   hash_voto char(64) not null unique,
   hash_anterior char(64),
   fecha_hora datetime not null default current_timestamp,
   foreign key (eleccion_id) references elecciones(id_eleccion),
   foreign key (candidato_id, eleccion_id) references candidatos(id_candidato, eleccion_id)
);

ALTER TABLE votos
ADD COLUMN nonce CHAR(64) NULL;

CREATE TABLE bitacora(
   id_evento bigint auto_increment primary key,
   usuario varchar(16),
   evento varchar(100) not null,
   descricpcion text,
   fecha_hora datetime not null default current_timestamp
);

DESCRIBE usuario;
DESCRIBE bitacora;
DESCRIBE votos;

SHOW TABLES;

SELECT *
FROM bitacora
ORDER BY fecha_hora DESC;

SELECT id_usuario, usuario, correo, rol
FROM usuario;

SELECT* FROM usuario;
SELECT * FROM candidatos;
SELECT * FROM votos;

SELECT DATABASE();

SELECT id_usuario,
       usuario,
       correo,
       clave_hash,
       fecha_registro,
       rol
FROM usuario;

SHOW TABLES;
DESCRIBE usuario;