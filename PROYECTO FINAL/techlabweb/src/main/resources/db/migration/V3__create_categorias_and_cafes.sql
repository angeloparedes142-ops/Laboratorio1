CREATE TABLE categorias_cafe (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    etiqueta VARCHAR(30) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_categorias_cafe_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

INSERT INTO categorias_cafe (id, nombre, etiqueta) VALUES
(1, 'Caliente', 'Café'),
(2, 'Frio', 'Fría');

CREATE TABLE cafes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    imagen VARCHAR(255) NOT NULL,
    categoria_id BIGINT NOT NULL,
    precio_desde DECIMAL(8,2) NOT NULL,
    precio_peque VARCHAR(20) NOT NULL,
    precio_mediano VARCHAR(20) NOT NULL,
    precio_grande VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_cafes_nombre UNIQUE (nombre),
    CONSTRAINT fk_cafes_categoria FOREIGN KEY (categoria_id)
        REFERENCES categorias_cafe (id),
    CONSTRAINT ck_cafes_precio_desde CHECK (precio_desde > 0)
) ENGINE=InnoDB;

INSERT INTO cafes (nombre, descripcion, imagen, categoria_id, precio_desde, precio_peque, precio_mediano, precio_grande) VALUES
('Espresso Clásico', 'Intenso y aromático, extraído a la perfección.', '/imagenes/espresso.jpg', 1, 6.00, 'S/ 6.00', 'S/ 8.00', '-'),
('Cappuccino', 'Partes iguales de espresso, leche vaporizada y espuma sedosa.', '/imagenes/cappuccino.jpg', 1, 9.00, 'S/ 9.00', 'S/ 11.00', 'S/ 13.00'),
('Americano', 'Espresso suavizado con agua caliente, ideal para disfrutar sin prisa.', '/imagenes/americano.jpg', 1, 7.00, 'S/ 7.00', 'S/ 9.00', 'S/ 11.00'),
('Café Mocha', 'Dulce combinación de espresso, chocolate, leche y crema batida.', '/imagenes/mocha.jpg', 1, 11.00, 'S/ 11.00', 'S/ 13.00', 'S/ 15.00'),
('Latte Macchiato', 'Abundante leche al vapor manchada con una carga concentrada de espresso.', '/imagenes/latte-macchiato.jpg', 1, 10.00, 'S/ 10.00', 'S/ 12.00', 'S/ 14.00'),
('Flat White', 'Doble espresso con leche microespumada para un sabor de café más intenso.', '/imagenes/flat-white.jpg', 1, 10.00, '-', 'S/ 10.00', '-'),
('Iced Caramel Latte', 'Café helado con un toque dulce de caramelo y leche fría.', '/imagenes/iced-caramel-latte.jpg', 2, 14.00, '-', 'S/ 14.00', 'S/ 16.00'),
('Cold Brew', 'Infusionado en frío por 18 horas para un sabor suave y con baja acidez.', '/imagenes/cafee.jpg', 2, 12.00, '-', 'S/ 12.00', 'S/ 15.00'),
('Frappé Clásico', 'Bebida licuada con hielo, base de café y coronada con crema.', '/imagenes/frappe-clasico.jpg', 2, 15.00, '-', 'S/ 15.00', 'S/ 18.00'),
('Iced Americano', 'Doble espresso sobre hielo y agua fría: limpio, directo y refrescante.', '/imagenes/iced-americano.jpg', 2, 8.00, 'S/ 8.00', 'S/ 10.00', 'S/ 12.00'),
('Iced Mocha', 'Espresso, chocolate y leche fría sobre hielo con crema batida.', '/imagenes/iced-mocha.jpg', 2, 14.00, '-', 'S/ 14.00', 'S/ 16.00'),
('Espresso Tonic', 'Espresso sobre agua tónica con hielo y un toque cítrico.', '/imagenes/espresso-tonic.jpg', 2, 13.00, '-', 'S/ 13.00', 'S/ 15.00'),
('Matcha Latte Frío', 'Té matcha batido con leche fría y hielo, suave y cremoso.', '/imagenes/matcha-latte-frio.jpg', 2, 14.00, '-', 'S/ 14.00', 'S/ 16.00'),
('Frappé de Chocolate', 'Chocolate intenso licuado con hielo, leche y crema batida.', '/imagenes/frappe-chocolate.jpg', 2, 15.00, '-', 'S/ 15.00', 'S/ 18.00'),
('Té Helado de Durazno', 'Té negro frío con durazno y hielo, ligero y frutal.', '/imagenes/te-helado-durazno.jpg', 2, 7.00, 'S/ 7.00', 'S/ 9.00', 'S/ 11.00');
