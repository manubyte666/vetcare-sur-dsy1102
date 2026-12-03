CREATE DATABASE IF NOT EXISTS vetcare_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE vetcare_db;

CREATE TABLE IF NOT EXISTS propietario (
    rut VARCHAR(12) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono CHAR(9) NOT NULL,
    CONSTRAINT pk_propietario PRIMARY KEY (rut)
);

CREATE TABLE IF NOT EXISTS atencion_veterinaria (
    codigo VARCHAR(8) NOT NULL,
    tipo_atencion ENUM('CONSULTA', 'PELUQUERIA') NOT NULL,
    nombre_mascota VARCHAR(60) NOT NULL,
    especie ENUM('Perro', 'Gato', 'Exótico') NOT NULL,
    peso_kg DECIMAL(5,2) NOT NULL,
    estado ENUM('Ingresada', 'En Atención', 'Finalizada', 'Entregada') NOT NULL DEFAULT 'Ingresada',
    rut_propietario VARCHAR(12) NOT NULL,
    es_urgencia BOOLEAN NULL,
    especialidad ENUM('General', 'Dermatología', 'Cardiología') NULL,
    tipo_corte ENUM('Baño Sanitario', 'Corte Completo', 'Deslanado') NULL,
    largo_pelaje ENUM('Corto', 'Mediano', 'Largo') NULL,
    costo_total INT NOT NULL,
    CONSTRAINT pk_atencion PRIMARY KEY (codigo),
    CONSTRAINT fk_atencion_propietario FOREIGN KEY (rut_propietario)
        REFERENCES propietario(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

INSERT INTO propietario (rut, nombre_completo, telefono) VALUES
('18456123-9', 'Camila Rojas Muñoz', '987654321'),
('19234876-2', 'Diego Fernández Soto', '912345678');

INSERT INTO atencion_veterinaria (
    codigo, tipo_atencion, nombre_mascota, especie, peso_kg, estado,
    rut_propietario, es_urgencia, especialidad, tipo_corte, largo_pelaje, costo_total
) VALUES
('VET-1001', 'CONSULTA', 'Max', 'Perro', 18.50, 'Ingresada', '18456123-9', TRUE, 'Cardiología', NULL, NULL, 38000),
('VET-1002', 'PELUQUERIA', 'Luna', 'Gato', 4.20, 'En Atención', '19234876-2', NULL, NULL, 'Baño Sanitario', 'Largo', 20000);
