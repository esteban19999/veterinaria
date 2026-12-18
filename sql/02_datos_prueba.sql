USE veterinaria_db;

INSERT IGNORE INTO especies (codigo, nombre, descripcion, clasificacion, activo) VALUES
('ESP-001', 'Canino', 'Perros domésticos de todas las razas', 'Doméstico', 1),
('ESP-002', 'Felino', 'Gatos domésticos y de interior', 'Doméstico', 1);

INSERT IGNORE INTO mascotas (codigo, nombre, especie, raza, peso, edad) VALUES
('MSC-001', 'Max', 'Canino', 'Golden Retriever', 28.50, 4),
('MSC-002', 'Luna', 'Felino', 'Siamés', 4.20, 2);

INSERT IGNORE INTO duenos (cedula, nombres, apellidos, email, telefono, direccion) VALUES
('1712345675', 'Ana María', 'Pérez Ruiz', 'ana.perez@correo.com', '0987654321', 'Av. Amazonas y Colón, Quito'),
('1723456789', 'Carlos Andrés', 'Gómez Vera', 'carlos.gomez@correo.com', '0991234567', 'La Carolina, Quito');

INSERT IGNORE INTO consultas (numero_factura, fecha, cedula_dueno, codigo_mascota, motivo, metodo_pago, costo) VALUES
('001-001-000000001', '2026-12-01', '1712345675', 'MSC-001', 'Vacunación anual y desparasitación', 'Tarjeta', 35.00),
('001-001-000000002', '2026-12-03', '1723456789', 'MSC-002', 'Control general y limpieza dental', 'Efectivo', 45.50);
