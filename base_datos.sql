-- Ejecutar en MySQL Workbench (solo una vez).
-- No necesitamos crear las tablas manualmente: JPA las genera al iniciar.
CREATE DATABASE IF NOT EXISTS clinica_citas
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Confirmar que la base existe:
SHOW DATABASES LIKE 'clinica_citas';
