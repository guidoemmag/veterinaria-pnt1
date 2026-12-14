-- =========================================================
--  Veterinaria ORT - Script de la base de datos
--  Se corre dentro del contenedor de MySQL:
--     mysql -u root -p      (clave: root)
--  y después se pega todo esto.
-- =========================================================

-- Para que las tildes y la ñ se guarden bien:
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS veterinaria;
USE veterinaria;

CREATE TABLE IF NOT EXISTS usuarios (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre  VARCHAR(60)  NOT NULL,
    email   VARCHAR(100) NOT NULL UNIQUE,
    clave   VARCHAR(60)  NOT NULL,
    rol     VARCHAR(20)  NOT NULL      -- ADMIN, RECEPCION o VETERINARIO
);

CREATE TABLE IF NOT EXISTS duenos (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(60)  NOT NULL,
    apellido  VARCHAR(60)  NOT NULL,
    dni       VARCHAR(8)   NOT NULL UNIQUE,
    telefono  VARCHAR(20)  NOT NULL,
    email     VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS veterinarios (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(60) NOT NULL,
    apellido      VARCHAR(60) NOT NULL,
    matricula     VARCHAR(20) NOT NULL UNIQUE,
    especialidad  VARCHAR(60) NOT NULL
);

CREATE TABLE IF NOT EXISTS mascotas (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre            VARCHAR(40) NOT NULL,
    especie           VARCHAR(20) NOT NULL,
    raza              VARCHAR(40),
    fecha_nacimiento  DATE,
    dueno_id          BIGINT NOT NULL,
    FOREIGN KEY (dueno_id) REFERENCES duenos(id)
);

CREATE TABLE IF NOT EXISTS turnos (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    mascota_id      BIGINT       NOT NULL,
    veterinario_id  BIGINT       NOT NULL,
    fecha_hora      DATETIME     NOT NULL,
    motivo          VARCHAR(200) NOT NULL,
    estado          VARCHAR(20)  NOT NULL,
    diagnostico     VARCHAR(500),
    FOREIGN KEY (mascota_id) REFERENCES mascotas(id),
    FOREIGN KEY (veterinario_id) REFERENCES veterinarios(id)
);

CREATE TABLE IF NOT EXISTS estudios (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    mascota_id       BIGINT       NOT NULL,
    veterinario_id   BIGINT       NOT NULL,
    tipo             VARCHAR(20)  NOT NULL,   -- SANGRE, ORINA, RADIOGRAFIA o ECOGRAFIA
    fecha_solicitud  DATE         NOT NULL,
    estado           VARCHAR(20)  NOT NULL,   -- SOLICITADO o CON_RESULTADO
    resultado        VARCHAR(500),
    fecha_resultado  DATE,
    FOREIGN KEY (mascota_id) REFERENCES mascotas(id),
    FOREIGN KEY (veterinario_id) REFERENCES veterinarios(id)
);

-- ---------------------------------------------------------
--  Datos de ejemplo
-- ---------------------------------------------------------
-- Un usuario por rol, para probar qué ve cada uno:
INSERT INTO usuarios (nombre, email, clave, rol) VALUES
    ('Administración', 'admin@veterinaria.com',     'admin1234', 'ADMIN'),
    ('Recepción',      'recepcion@veterinaria.com', 'vet1234',   'RECEPCION'),
    ('Dr. Sosa',       'sosa@veterinaria.com',      'sosa1234',  'VETERINARIO');

INSERT INTO duenos (nombre, apellido, dni, telefono, email) VALUES
    ('Ana',    'Gómez',     '30123456', '11 5555-1234', 'ana.gomez@mail.com'),
    ('Carlos', 'Pérez',     '28987654', '11 4444-9876', NULL),
    ('Lucía',  'Fernández', '35111222', '11 3333-4567', 'lucia.f@mail.com');

INSERT INTO veterinarios (nombre, apellido, matricula, especialidad) VALUES
    ('Martín', 'Sosa', 'MP-1021', 'Clínica general'),
    ('Laura',  'Ruiz', 'MP-2045', 'Dermatología');

INSERT INTO mascotas (nombre, especie, raza, fecha_nacimiento, dueno_id) VALUES
    ('Firulais', 'PERRO', 'Labrador', '2019-03-10', 1),
    ('Michi',    'GATO',  'Siamés',   '2021-07-02', 1),
    ('Rocky',    'PERRO', 'Mestizo',  '2016-11-20', 2),
    ('Pepe',     'AVE',   'Canario',  NULL,         3);

-- Turnos con fechas relativas a HOY (así siempre hay algo para mostrar):
INSERT INTO turnos (mascota_id, veterinario_id, fecha_hora, motivo, estado, diagnostico) VALUES
    -- historia clínica (ya atendidos, hace un mes)
    (1, 1, TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '10:00:00'), 'Vacuna antirrábica anual', 'ATENDIDO',
        'Se aplicó vacuna antirrábica. Control en 12 meses.'),
    (2, 2, TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '11:30:00'), 'Picazón en el lomo', 'ATENDIDO',
        'Dermatitis leve. Champú medicado por 2 semanas.'),
    -- pendiente de ayer: para mostrar "Atender"
    (3, 1, TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '16:00:00'), 'Control de peso', 'PENDIENTE', NULL),
    -- próximos
    (1, 1, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '10:00:00'), 'Control post vacuna', 'PENDIENTE', NULL),
    (2, 2, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '15:30:00'), 'Control dermatológico', 'PENDIENTE', NULL);

-- Estudios: uno de sangre con resultado y otro esperando resultado.
INSERT INTO estudios (mascota_id, veterinario_id, tipo, fecha_solicitud, estado, resultado, fecha_resultado) VALUES
    (1, 1, 'SANGRE', CURDATE() - INTERVAL 30 DAY, 'CON_RESULTADO',
        'Hemograma normal. Glucemia 95 mg/dl. Sin alteraciones.', CURDATE() - INTERVAL 28 DAY),
    (3, 1, 'SANGRE', CURDATE() - INTERVAL 1 DAY, 'SOLICITADO', NULL, NULL);
