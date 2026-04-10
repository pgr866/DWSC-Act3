-- Crear tabla de usuarios
CREATE TABLE sampleusers (
    username text NOT NULL,
    password text NOT NULL,
    dni text NOT NULL,
    name text NOT NULL,
    surnames text NOT NULL,
    age integer NOT NULL,
    PRIMARY KEY (username)
);

-- Usuario de prueba
INSERT INTO sampleusers (username, password, dni, name, surnames, age)
VALUES ('admin', 'estudiante', '12345678Z', 'Juan', 'Pérez García', 25);
