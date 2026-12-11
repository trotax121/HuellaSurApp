##ponerse vio linea1
DROP DATABASE IF EXISTS huellasur_db;
CREATE DATABASE huellasur_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE huellasur_db;
##base de datos
CREATE TABLE tutor (
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE atencion_veterinaria (
    codigo_ficha VARCHAR(8) PRIMARY KEY,
    motivo_consulta VARCHAR(255) NOT NULL,
    peso_kg DECIMAL(5,2) NOT NULL,
    edad_anios INT NOT NULL,
    estado ENUM('Ingresada', 'En atención', 'Finalizada', 'Retirada') NOT NULL DEFAULT 'Ingresada',
    tipo_atencion ENUM('CANINA', 'FELINA') NOT NULL,
    rut_tutor VARCHAR(12) NOT NULL,
    CONSTRAINT fk_atencion_tutor FOREIGN KEY (rut_tutor)
        REFERENCES tutor(rut) ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE atencion_canina (
    codigo_ficha VARCHAR(8) PRIMARY KEY,
    tamano_raza ENUM('Pequeño', 'Mediano', 'Grande') NOT NULL,
    requiere_sedacion BOOLEAN NOT NULL,
    CONSTRAINT fk_canina_atencion FOREIGN KEY (codigo_ficha)
        REFERENCES atencion_veterinaria(codigo_ficha) ON DELETE CASCADE
);

CREATE TABLE atencion_felina (
    codigo_ficha VARCHAR(8) PRIMARY KEY,
    estilo_vida ENUM('Indoor', 'Outdoor') NOT NULL,
    temperamento ENUM('Dócil', 'Nervioso', 'Agresivo') NOT NULL,
    CONSTRAINT fk_felina_atencion FOREIGN KEY (codigo_ficha)
        REFERENCES atencion_veterinaria(codigo_ficha) ON DELETE CASCADE
);

-- Datos de prueba iniciales para demostración
INSERT INTO tutor (rut, nombre_completo, telefono) VALUES
('12345678-9', 'Camila Soto Rojas', '987654321'),
('15432198-K', 'Diego Muñoz Silva', '912345678'),
('18765432-1', 'Valentina Pérez Vera', '956781234');

INSERT INTO atencion_veterinaria (codigo_ficha, motivo_consulta, peso_kg, edad_anios, estado, tipo_atencion, rut_tutor) VALUES
('HS-00001', 'Control anual y vacunación séxtuple', 18.50, 4, 'Ingresada', 'CANINA', '12345678-9'),
('HS-00002', 'Limpieza dental profunda con anestesia', 28.00, 6, 'En atención', 'CANINA', '15432198-K'),
('HS-00003', 'Esterilización y control postoperatorio', 4.20, 2, 'Finalizada', 'FELINA', '18765432-1');

INSERT INTO atencion_canina (codigo_ficha, tamano_raza, requiere_sedacion) VALUES
('HS-00001', 'Mediano', FALSE),
('HS-00002', 'Grande', TRUE);

INSERT INTO atencion_felina (codigo_ficha, estilo_vida, temperamento) VALUES
('HS-00003', 'Indoor', 'Nervioso');
