CREATE DATABASE IF NOT EXISTS bd_minimarket_inventario
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE bd_minimarket_inventario;

DROP TABLE IF EXISTS movimientos;
DROP TABLE IF EXISTS lotes_vencimiento;
DROP TABLE IF EXISTS productos;
DROP TABLE IF EXISTS categorias;
DROP TABLE IF EXISTS usuarios;

CREATE TABLE usuarios (
    id_usuario BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL
);

CREATE TABLE categorias (
    id_categoria BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_categoria VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE productos (
    id_producto BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    stock_minimo INT NOT NULL DEFAULT 5,
    stock_total INT NOT NULL DEFAULT 0,
    id_categoria BIGINT NOT NULL,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria)
);

CREATE TABLE lotes_vencimiento (
    id_lote BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo_lote VARCHAR(30) NOT NULL,
    id_producto BIGINT NOT NULL,
    cantidad INT NOT NULL,
    fecha_ingreso DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    estado_alerta VARCHAR(15) NOT NULL,
    CONSTRAINT fk_lote_producto FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

CREATE TABLE movimientos (
    id_movimiento BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_lote BIGINT NOT NULL,
    id_producto BIGINT NOT NULL,
    id_usuario BIGINT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    observacion VARCHAR(200),
    fecha_registro DATETIME NOT NULL,
    CONSTRAINT fk_mov_lote FOREIGN KEY (id_lote) REFERENCES lotes_vencimiento(id_lote),
    CONSTRAINT fk_mov_producto FOREIGN KEY (id_producto) REFERENCES productos(id_producto),
    CONSTRAINT fk_mov_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

-- Usuarios de prueba (Administrador y Reponedor)
INSERT INTO usuarios (nombre, username, password, rol) VALUES
('Aarón Dávalos', 'admin', 'admin123', 'ADMINISTRADOR'),
('Carlos Mendoza', 'reponedor', 'repo123', 'REPONEDOR');

-- Categorías
INSERT INTO categorias (nombre_categoria) VALUES
('Lácteos'),
('Embutidos'),
('Panadería'),
('Bebidas'),
('Abarrotes');

-- Productos
INSERT INTO productos (nombre, precio_unitario, stock_minimo, stock_total, id_categoria) VALUES
('Yogurt Fresa Gloria 1L', 6.50, 10, 24, 1),
('Queso Edam Laive 200g', 9.90, 8, 12, 1),
('Leche Evaporada Gloria 400g', 4.20, 20, 48, 1),
('Jamonada de Pollo San Fernando 250g', 5.80, 10, 15, 2),
('Pan de Molde Blanco Bimbo', 7.50, 6, 10, 3),
('Inca Kola 1.5L', 6.00, 12, 36, 4),
('Arroz Costeño 1kg', 4.90, 15, 50, 5);

-- Lotes con fechas dinámicas (siempre habrá ROJO, AMARILLO y VERDE)
INSERT INTO lotes_vencimiento (codigo_lote, id_producto, cantidad, fecha_ingreso, fecha_vencimiento, estado_alerta) VALUES
('LT-1001', 1, 24, DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'ROJO'),
('LT-1002', 2, 12, DATE_SUB(CURDATE(), INTERVAL 8 DAY), DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'ROJO'),
('LT-1003', 4, 15, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'AMARILLO'),
('LT-1004', 5, 10, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'AMARILLO'),
('LT-1005', 3, 48, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 60 DAY), 'VERDE'),
('LT-1006', 6, 36, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 90 DAY), 'VERDE'),
('LT-1007', 7, 50, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 120 DAY), 'VERDE');

-- Movimientos iniciales de ejemplo
INSERT INTO movimientos (id_lote, id_producto, id_usuario, tipo, cantidad, observacion, fecha_registro) VALUES
(1, 1, 2, 'INGRESO', 30, 'Recepción proveedor Gloria', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(1, 1, 2, 'VENTA', 6, 'Reposición y venta regular', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 2, 2, 'INGRESO', 14, 'Recepción proveedor Laive', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(2, 2, 1, 'MERMA', 2, 'Empaque dañado en almacén', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 4, 2, 'INGRESO', 15, 'Recepción semanal', DATE_SUB(NOW(), INTERVAL 5 DAY));
