-- biblioteca.sql: las tablas de la biblioteca y unos datos de ejemplo

CREATE TABLE autores (
    id          INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    nacimiento  INTEGER
);

CREATE TABLE libros (
    id           INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    isbn         VARCHAR(17)  NOT NULL UNIQUE,
    titulo       VARCHAR(200) NOT NULL,
    anio         INTEGER      CHECK (anio > 0),
    autor_id     INTEGER      NOT NULL REFERENCES autores (id),
    ejemplares   INTEGER      NOT NULL CHECK (ejemplares > 0),
    disponibles  INTEGER      NOT NULL,
    CHECK (disponibles BETWEEN 0 AND ejemplares)
);

CREATE TABLE socios (
    id      INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre  VARCHAR(100) NOT NULL,
    email   VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE prestamos (
    id                INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    socio_id          INTEGER NOT NULL REFERENCES socios (id),
    libro_id          INTEGER NOT NULL REFERENCES libros (id),
    fecha_prestamo    DATE    NOT NULL,
    fecha_devolucion  DATE,
    CHECK (fecha_devolucion IS NULL OR fecha_devolucion >= fecha_prestamo)
);

INSERT INTO autores (nombre, nacimiento) VALUES
    ('Jorge Luis Borges', 1899),
    ('Isabel Allende', 1942),
    ('Carmen Laforet', 1921),
    ('Eduardo Mendoza', 1943),
    ('Rosa Montero', 1951),
    ('Miguel de Cervantes', 1547),
    ('Almudena Grandes', 1960);

INSERT INTO libros (isbn, titulo, anio, autor_id, ejemplares, disponibles) VALUES
    ('978-84-0000-001-1', 'Ficciones', 1944, 1, 2, 1),
    ('978-84-0000-002-8', 'El Aleph', 1949, 1, 1, 0),
    ('978-84-0000-003-5', 'Paula', 1994, 2, 2, 2),
    ('978-84-0000-004-2', 'Eva Luna', 1987, 2, 1, 0),
    ('978-84-0000-005-9', 'Nada', 1945, 3, 2, 2),
    ('978-84-0000-006-6', 'La ciudad de los prodigios', 1986, 4, 1, 1),
    ('978-84-0000-007-3', 'La loca de la casa', 2003, 5, 1, 1),
    ('978-84-0000-008-0', 'Don Quijote de la Mancha', 1605, 6, 3, 2);

INSERT INTO socios (nombre, email) VALUES
    ('Ana Ruiz', 'ana.ruiz@example.org'),
    ('Pau Ferrer', 'pau.ferrer@example.org'),
    ('Marta Vidal', 'marta.vidal@example.org'),
    ('Joan Pons', 'joan.pons@example.org');

INSERT INTO prestamos (socio_id, libro_id, fecha_prestamo, fecha_devolucion) VALUES
    (1, 1, DATE '2026-10-01', NULL),
    (1, 2, DATE '2026-10-15', NULL),
    (2, 8, DATE '2026-10-20', NULL),
    (2, 3, DATE '2026-09-01', DATE '2026-09-20'),
    (3, 4, DATE '2026-11-02', NULL),
    (3, 1, DATE '2026-09-10', DATE '2026-10-01'),
    (1, 5, DATE '2026-08-05', DATE '2026-08-30');
