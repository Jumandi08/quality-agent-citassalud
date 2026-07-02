MERGE INTO paciente (id, nombre, telefono_wa) KEY (id)
VALUES ('550e8400-e29b-41d4-a716-446655440010', 'Ana García', '+593987654321');

MERGE INTO medico (id, nombre, especialidad, consultorio) KEY (id)
VALUES ('550e8400-e29b-41d4-a716-446655440002', 'Dr. Carlos Pérez', 'Medicina General', 'Consultorio 3');

MERGE INTO franja_horaria (id, medico_id, fecha, hora_inicio, hora_fin, disponible, version) KEY (id)
VALUES ('550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440002', '2026-07-15', '09:00', '09:30', TRUE, 0);

MERGE INTO franja_horaria (id, medico_id, fecha, hora_inicio, hora_fin, disponible, version) KEY (id)
VALUES ('550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440002', '2026-07-15', '09:30', '10:00', TRUE, 0);

MERGE INTO franja_horaria (id, medico_id, fecha, hora_inicio, hora_fin, disponible, version) KEY (id)
VALUES ('550e8400-e29b-41d4-a716-446655440004', '550e8400-e29b-41d4-a716-446655440002', '2026-07-15', '10:00', '10:30', FALSE, 0);
