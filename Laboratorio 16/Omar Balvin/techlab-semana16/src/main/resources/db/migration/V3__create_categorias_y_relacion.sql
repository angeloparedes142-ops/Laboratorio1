CREATE TABLE categorias (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(80) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_categorias_nombre UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO categorias (id, nombre) VALUES
(1, 'Front-end'),
(2, 'Back-end'),
(3, 'DevOps y Cloud'),
(4, 'Base de Datos');

ALTER TABLE cursos
    ADD COLUMN categoria_id BIGINT NULL;

UPDATE cursos SET categoria_id = 2 WHERE categoria_id IS NULL;

ALTER TABLE cursos
    MODIFY COLUMN categoria_id BIGINT NOT NULL,
    ADD CONSTRAINT fk_cursos_categoria
        FOREIGN KEY (categoria_id) REFERENCES categorias (id);
