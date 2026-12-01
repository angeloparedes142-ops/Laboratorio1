CREATE TABLE postres (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    precio DOUBLE NOT NULL,
    imagen VARCHAR(255),
    ingredientes VARCHAR(255),
    calorias INT,
    tamano VARCHAR(50),
    disponibilidad VARCHAR(32),
    PRIMARY KEY (id),
    CONSTRAINT uk_postres_nombre UNIQUE (nombre),
    CONSTRAINT ck_postres_precio CHECK (precio >= 0)
) ENGINE=InnoDB;

CREATE TABLE reservas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    fecha VARCHAR(20) NOT NULL,
    hora VARCHAR(20) NOT NULL,
    personas INT NOT NULL,
    ocasion VARCHAR(80),
    comentario VARCHAR(500),
    PRIMARY KEY (id),
    CONSTRAINT ck_reservas_personas CHECK (personas BETWEEN 1 AND 20)
) ENGINE=InnoDB;
