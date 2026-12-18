CREATE DATABASE IF NOT EXISTS tienda_videojuegos
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE tienda_videojuegos;

CREATE TABLE GENERO (
                        id_genero INT AUTO_INCREMENT PRIMARY KEY,
                        nombre VARCHAR(60) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE DESARROLLADORA (
                                id_desarrolladora INT AUTO_INCREMENT PRIMARY KEY,
                                nombre VARCHAR(100) NOT NULL UNIQUE,
                                pais VARCHAR(60) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE PRODUCTO_DIGITAL (
                                  id_producto INT AUTO_INCREMENT PRIMARY KEY,
                                  titulo VARCHAR(120) NOT NULL,
                                  precio_base DECIMAL(10, 2) NOT NULL CHECK (precio_base >= 0),
                                  fecha_lanzamiento DATE NOT NULL,
                                  tipo_producto VARCHAR(20) NOT NULL,
                                  id_genero INT NOT NULL,
                                  id_desarrolladora INT NOT NULL,

                                  tamano_gb DECIMAL(6, 2) NULL,
                                  plataformas VARCHAR(100) NULL,
                                  tipo_contenido VARCHAR(60) NULL,
                                  duracion_meses INT NULL,
                                  FOREIGN KEY (id_genero) REFERENCES GENERO(id_genero),
                                  FOREIGN KEY (id_desarrolladora) REFERENCES DESARROLLADORA(id_desarrolladora)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO GENERO (nombre) VALUES ('Horror'), ('Acción'), ('RPG'), ('Survival');
INSERT INTO DESARROLLADORA (nombre, pais) VALUES ('Konami', 'Japón'), ('Capcom', 'Japón'), ('Toby Fox', 'EE.UU.');

INSERT INTO PRODUCTO_DIGITAL (titulo, precio_base, fecha_lanzamiento, tipo_producto, id_genero, id_desarrolladora, tamano_gb, plataformas)
VALUES ('Silent Hill 2 Remake', 49990.00, '2024-10-08', 'JUEGO', 1, 1, 50.0, 'PC, PS5');

INSERT INTO PRODUCTO_DIGITAL (titulo, precio_base, fecha_lanzamiento, tipo_producto, id_genero, id_desarrolladora, tipo_contenido)
VALUES ('Resident Evil 4: Separate Ways', 9990.00, '2023-09-21', 'DLC', 2, 2, 'Expansión de Historia');

INSERT INTO PRODUCTO_DIGITAL (titulo, precio_base, fecha_lanzamiento, tipo_producto, id_genero, id_desarrolladora, duracion_meses)
VALUES ('Game Pass Ultimate', 11990.00, '2025-01-01', 'SUSCRIPCION', 3, 3, 1);