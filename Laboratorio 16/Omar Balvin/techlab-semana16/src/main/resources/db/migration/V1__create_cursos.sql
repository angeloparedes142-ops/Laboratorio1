CREATE TABLE cursos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(120) NOT NULL,
    horas INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_cursos_titulo UNIQUE (titulo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
