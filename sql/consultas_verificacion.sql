-- Pruebas visuales en MySQL Workbench después de ejecutar Spring Boot.
USE clinica_citas;
SHOW TABLES;
SELECT id, nombre, correo, rol FROM usuarios ORDER BY id DESC LIMIT 5;
SELECT id, paciente_id, medico, fecha, hora, motivo, estado
  FROM citas ORDER BY id DESC LIMIT 10;
-- CONFIRMADA y SOLICITADA son estados activos.
-- CANCELADA no elimina la fila.
