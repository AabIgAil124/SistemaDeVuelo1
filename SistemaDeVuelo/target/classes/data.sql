-- categorias
INSERT INTO categoria (nombre, descripcion, beneficio) VALUES ('Economica','Tarifa basica para viajes nacionales','Equipaje de mano');
INSERT INTO categoria (nombre, descripcion, beneficio) VALUES ('Ejecutiva','Mayor comodidad y prioridad','Equipaje en bodega');
INSERT INTO categoria (nombre, descripcion, beneficio) VALUES ('Flexible','Permite cambio de fecha','Cambio sin penalidad');

-- vuelos
INSERT INTO vuelo (codigo, origen, destino, fecha_salida, asientos_disponibles, precio, categoria_id) VALUES ('AVP-101','Lima','Cusco','2026-05-12T08:30:00',24,189.90,1);
INSERT INTO vuelo (codigo, origen, destino, fecha_salida, asientos_disponibles, precio, categoria_id) VALUES ('AVP-204','Lima','Arequipa','2026-05-13T14:10:00',24,219.00,2);
INSERT INTO vuelo (codigo, origen, destino, fecha_salida, asientos_disponibles, precio, categoria_id) VALUES ('AVP-318','Lima','Tarapoto','2026-05-14T10:45:00',24,249.50,3);

-- clientes
INSERT INTO cliente (nombres, documento, email, telefono) VALUES ('Juan Perez','DNI 45678912','juan@mail.com','987654321');
INSERT INTO cliente (nombres, documento, email, telefono) VALUES ('Maria Lopez','DNI 45881236','maria@mail.com','987654322');

-- usuarios
INSERT INTO usuario (usuario, nombre_completo, email, rol, activo) VALUES ('admin','Administrador General','admin@aeropasajes.pe','Administrador', true);
INSERT INTO usuario (usuario, nombre_completo, email, rol, activo) VALUES ('ventas','Operador de Ventas','ventas@aeropasajes.pe','Vendedor', true);
INSERT INTO usuario (usuario, nombre_completo, email, rol, activo) VALUES ('soporte','Mesa de Ayuda','soporte@aeropasajes.pe','Soporte', true);

-- promociones
INSERT INTO promocion (titulo, ruta, precio_oferta, vigente_hasta) VALUES ('Escapada a Cusco','Lima - Cusco',159.00,'2026-06-30');
INSERT INTO promocion (titulo, ruta, precio_oferta, vigente_hasta) VALUES ('Ruta del sur','Lima - Arequipa',179.00,'2026-05-31');
INSERT INTO promocion (titulo, ruta, precio_oferta, vigente_hasta) VALUES ('Sol y selva','Lima - Tarapoto',199.00,'2026-06-15');

-- reservas (link Clientes and Vuelos)
INSERT INTO reserva (cliente_id, vuelo_id, cantidad_pasajes, total, estado, metodo_pago, asientos, usuario_cliente, fecha_registro) VALUES (1,1,2,379.80,'Confirmada','Tarjeta','1A,1B','admin', NOW());
INSERT INTO reserva (cliente_id, vuelo_id, cantidad_pasajes, total, estado, metodo_pago, asientos, usuario_cliente, fecha_registro) VALUES (2,2,1,219.00,'Pendiente','Efectivo','2A','ventas', NOW());
