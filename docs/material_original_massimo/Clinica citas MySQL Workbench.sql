
USE clinica_citas;

SHOW TABLES;


USE clinica_citas;

SELECT COUNT(*) AS total_usuarios
FROM usuarios;


USE clinica_citas;

SELECT *
FROM citas
LIMIT 5;


USE clinica_citas;

SELECT *
FROM citas
ORDER BY id DESC
LIMIT 5;
