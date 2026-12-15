# Comprobaciones realizadas y estado de validación

## Verificado en IntelliJ por Massimo el 12/12/2026

- Compilación Maven del proyecto integrado (`pom.xml`): **BUILD SUCCESS**.
- JUnit (`cr.ac.clinica.ServicioCitasTest`): **9 pruebas ejecutadas, 0 fallos, 0 errores, 0 omitidas**.
- Maven compiló para Java 21 (`release 21`), y el proceso de las pruebas se ejecutó con JDK 27. Si el profesor exige ejecución con Java 21, repetir los tests con JDK 21.
- Los tests usan H2 en memoria (`jdbc:h2:mem:clinica_pruebas`), no la base de datos MySQL local.
- Aplicación iniciada con MySQL en `clinica_citas_pruebas`; vistas y flujos de registro/inicio de sesión, solicitud, asignación de médico, agendas diaria/semanal y cancelación verificados.
- Postman API: GET, POST (201), GET por id (200), PATCH cancelación (200).
- Seguridad: sin autenticación 401, PACIENTE no entra a /admin (403), consulta y cancelación de cita ajena rechazadas (404), y cita ajena permanece `SOLICITADA` según GET de su propietario.
- Validaciones: fecha pasada rechazada (400), nueva reserva en franja ocupada rechazada (400).

## Límites importantes

- Estos resultados corresponden al código original de IntelliJ probado por Massimo. En la copia consolidada solo se actualizaron documentos, datos de ejemplo de Postman y organización de archivos; no se volvió a ejecutar Maven en este entorno.
- Las pruebas manuales cubren escenarios concretos, no todos los posibles; no son una auditoría de seguridad exhaustiva.
- `clinica_citas` es la base principal documentada. `clinica_citas_pruebas` fue la base local de pruebas; los datos no se empaquetaron ni se migraron.
- No se ha demostrado compatibilidad completa de ejecución con JDK 21, concurrencia real ni despliegue en producción.
- Antes de compartir con Allan: exportar/importar el ZIP en una carpeta limpia, ejecutar Maven > Lifecycle > test, iniciar con su propio MySQL y comprobar acceso.
