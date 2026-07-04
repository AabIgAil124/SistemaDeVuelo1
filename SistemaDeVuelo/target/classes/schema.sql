
CREATE TABLE IF NOT EXISTS categoria (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100),
  descripcion VARCHAR(500),
  beneficio VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS vuelo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(50),
  origen VARCHAR(100),
  destino VARCHAR(100),
  fecha_salida TIMESTAMP,
  asientos_disponibles INT,
  precio DECIMAL(10,2),
  categoria_id BIGINT,
  CONSTRAINT fk_vuelo_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id)
);

CREATE TABLE IF NOT EXISTS cliente (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombres VARCHAR(200),
  documento VARCHAR(100),
  email VARCHAR(150),
  telefono VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS usuario (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario VARCHAR(100),
  nombre_completo VARCHAR(200),
  email VARCHAR(150),
  rol VARCHAR(50),
  activo BOOLEAN
);

CREATE TABLE IF NOT EXISTS promocion (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  titulo VARCHAR(200),
  ruta VARCHAR(200),
  precio_oferta DECIMAL(10,2),
  vigente_hasta DATE
);

CREATE TABLE IF NOT EXISTS reserva (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  cliente_id BIGINT,
  vuelo_id BIGINT,
  cantidad_pasajes INT,
  total DECIMAL(12,2),
  estado VARCHAR(50),
  metodo_pago VARCHAR(100),
  asientos VARCHAR(255),
  usuario_cliente VARCHAR(100),
  fecha_registro TIMESTAMP,
  CONSTRAINT fk_reserva_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id),
  CONSTRAINT fk_reserva_vuelo FOREIGN KEY (vuelo_id) REFERENCES vuelo(id)
);

