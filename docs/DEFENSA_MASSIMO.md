# Defensa breve del proyecto - Parte de Massimo

## 1. Presentación (20 segundos)

«Nuestro proyecto grupal es un Sistema de Gestión de Citas Médicas desarrollado con Java, Spring Boot, MySQL y Thymeleaf. Mi parte se centró en el registro y acceso de pacientes y en permitirles solicitar, consultar y cancelar sus propias citas.»

## 2. ¿Qué desarrollé? (40 segundos)

«Organicé el código en capas. El controlador recibe la solicitud del usuario, el servicio valida las reglas del negocio y el repositorio guarda o consulta los datos mediante Spring Data JPA. Usamos las entidades `Usuario` y `Cita`, relacionadas para saber qué paciente es dueño de cada cita. Las contraseñas se guardan con un hash BCrypt, no en texto normal.»

## 3. Demostración (40 segundos)

«Primero registro un usuario de prueba y luego inicio sesión. Desde el portal solicito una cita con fecha, hora y motivo. El sistema revisa el horario antes de guardarla en `clinica_citas`. Después la cancelo y muestro en MySQL que el registro sigue existiendo, pero su estado cambia a `CANCELADA`. Así se mantiene el historial y se libera el horario.»

## 4. Problemas encontrados y cómo los abordamos (40 segundos)

«Cuando revisamos las dos partes, vimos que estaban usando bases de datos distintas: mi módulo `clinica_citas` y el administrativo `citas_medicas`. También el módulo administrativo guardaba el nombre del paciente como texto, mientras que mi módulo utiliza una relación con usuarios. Lo solucionamos unificando la entidad de cita y usando una sola base de datos. Además, recuperamos la seguridad del acceso administrativo y añadimos rutas REST `api/v1` con métodos GET, POST y PATCH, para probarlas en Postman.»

## 5. ¿Qué aporta mi parte y por qué lo hicimos así? (20 segundos)

«Separar controladores, servicios y repositorios permite que el código sea más fácil de mantener. La relación entre usuario y cita evita que los pacientes consulten o cancelen citas ajenas. Y conservar las citas canceladas es útil para tener historial.»

## 6. Conclusión (15 segundos)

«Este proyecto me ayudó a comprender cómo se conectan la interfaz web, la lógica de Spring Boot y la base de datos MySQL. También aprendí que integrar un proyecto en equipo no es solo copiar carpetas: hay que unificar modelos, revisar permisos y probar que todo funcione como un único sistema.»

## Preguntas probables del profesor

**¿Qué es `@Controller`?** Gestiona solicitudes web y devuelve vistas Thymeleaf.

**¿Qué es `@RestController`?** Devuelve datos, normalmente JSON; se usa en los endpoints `/api/v1/citas`.

**¿Por qué servicio?** Guarda las reglas de negocio fuera del controlador.

**¿Por qué repositorio?** Es la capa que utiliza Spring Data JPA para acceder a MySQL.

**¿Qué es JPA/Hibernate?** Son herramientas que relacionan entidades Java con tablas de una base de datos.

**¿Qué hace `@ManyToOne`?** Representa que muchas citas pueden pertenecer a un mismo paciente.

**¿Qué ocurre al cancelar?** Cambiamos el estado a `CANCELADA` y liberamos su reserva, sin borrar el registro.

**¿Qué problema había al unir ambas partes?** Dos modelos y dos bases de datos diferentes. Unificamos las citas alrededor de `usuarios` y `citas`.

**¿Cómo protegemos los datos?** Roles con Spring Security; el paciente solo puede trabajar con sus propias citas.

**¿Está todo probado?** No afirmés que está 100 % validado sin ejecutar en tu PC Maven, las pantallas integradas, MySQL y Postman. El flujo del portal de Massimo se había probado antes; la versión unificada requiere pruebas finales.

**Nota para una defensa honesta:** adaptá las frases a lo que entendés y a lo que personalmente probaste. La integración fue preparada con asistencia de IA; repasá cada cambio para poder defenderlo.
