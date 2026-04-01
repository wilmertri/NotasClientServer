-- CLIENT-SERVER: Datos de ejemplo cargados automáticamente al arrancar el servidor.
-- El cliente web muestra estos datos sin ninguna configuración adicional.

-- Estudiantes (IDs generados automáticamente: 1, 2, 3 en orden de inserción)
INSERT INTO estudiantes (nombre, codigo, email) VALUES
('Carlos Martínez',  '20241001', 'carlos.martinez@unisabana.edu.co'),
('Laura Gómez',      '20241002', 'laura.gomez@unisabana.edu.co'),
('Andrés Rodríguez', '20241003', 'andres.rodriguez@unisabana.edu.co');

-- Materias (IDs generados automáticamente: 1, 2 en orden de inserción)
INSERT INTO materias (nombre, codigo, creditos, peso_corte1, peso_corte2, peso_corte3) VALUES
('Arquitectura de Software', 'ARQ-301', 3, 30, 30, 40),
('Bases de Datos',           'BD-201',  3, 35, 35, 30);

-- Notas de ejemplo
-- Carlos: tiene notas en Arquitectura (cortes 1 y 2) y Bases de Datos (corte 1)
-- IDs omitidos: H2 los genera con IDENTITY para evitar conflictos con la secuencia
INSERT INTO notas (estudiante_id, materia_id, corte, valor) VALUES
(1, 1, 1, 4.2),
(1, 1, 2, 3.8),
(1, 2, 1, 3.5);

-- Laura: tiene notas en Arquitectura (corte 1) y Bases de Datos (cortes 1 y 2)
INSERT INTO notas (estudiante_id, materia_id, corte, valor) VALUES
(2, 1, 1, 4.5),
(2, 2, 1, 3.0),
(2, 2, 2, 3.7);

-- Andrés: tiene nota en Bases de Datos (corte 1) - nota baja para mostrar reprobado
INSERT INTO notas (estudiante_id, materia_id, corte, valor) VALUES
(3, 2, 1, 2.1);
