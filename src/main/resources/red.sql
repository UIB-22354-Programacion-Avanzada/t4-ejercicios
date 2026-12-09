-- red.sql: los equipos de una red y las mediciones de latencia que se les hacen

CREATE TABLE equipos (
    id      INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre  VARCHAR(50) NOT NULL UNIQUE,
    ip      VARCHAR(39) NOT NULL UNIQUE,
    tipo    VARCHAR(20) NOT NULL CHECK (tipo IN ('router', 'switch', 'servidor', 'punto de acceso'))
);

CREATE TABLE mediciones (
    id           INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    equipo_id    INTEGER   NOT NULL REFERENCES equipos (id),
    instante     TIMESTAMP NOT NULL,
    latencia_ms  INTEGER   CHECK (latencia_ms >= 0)
);

INSERT INTO equipos (nombre, ip, tipo) VALUES
    ('router-central', '10.0.0.1', 'router'),
    ('switch-planta1', '10.0.1.2', 'switch'),
    ('servidor-web', '10.0.2.10', 'servidor'),
    ('ap-biblioteca', '10.0.3.20', 'punto de acceso');

INSERT INTO mediciones (equipo_id, instante, latencia_ms) VALUES
    (1, TIMESTAMP '2026-11-20 10:00:00', 2),
    (1, TIMESTAMP '2026-11-20 10:01:00', 3),
    (1, TIMESTAMP '2026-11-20 10:02:00', 2),
    (1, TIMESTAMP '2026-11-20 10:03:00', 4),
    (3, TIMESTAMP '2026-11-20 10:00:00', 12),
    (3, TIMESTAMP '2026-11-20 10:01:00', 15),
    (3, TIMESTAMP '2026-11-20 10:02:00', 48),
    (3, TIMESTAMP '2026-11-20 10:03:00', 14),
    (4, TIMESTAMP '2026-11-20 10:00:00', 25),
    (4, TIMESTAMP '2026-11-20 10:01:00', NULL),
    (4, TIMESTAMP '2026-11-20 10:02:00', 31),
    (4, TIMESTAMP '2026-11-20 10:03:00', NULL);
