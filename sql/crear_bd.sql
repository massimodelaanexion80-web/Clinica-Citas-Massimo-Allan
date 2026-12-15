-- Ejecutar una vez en MySQL Workbench si la base no existe.
-- No borra tablas ni pacientes existentes.
CREATE DATABASE IF NOT EXISTS clinica_citas
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE clinica_citas;
SHOW TABLES;
