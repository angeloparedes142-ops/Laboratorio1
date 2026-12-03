CREATE TABLE categorias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO categorias (nombre) VALUES ('Programación');
INSERT INTO categorias (nombre) VALUES ('Backend');
INSERT INTO categorias (nombre) VALUES ('Frontend');
INSERT INTO categorias (nombre) VALUES ('Base de Datos');

ALTER TABLE cursos ADD COLUMN categoria_id BIGINT;
UPDATE cursos SET categoria_id = 1 WHERE categoria_id IS NULL;
ALTER TABLE cursos MODIFY COLUMN categoria_id BIGINT NOT NULL;

ALTER TABLE cursos ADD CONSTRAINT fk_cursos_categorias FOREIGN KEY (categoria_id) REFERENCES categorias(id);
CREATE INDEX idx_cursos_categoria_id ON cursos(categoria_id);
