# Cambios de integración y problemas solucionados

## Qué había en los proyectos

- Massimo: `clinica_citas` con `usuarios` y `citas`; `Cita` contiene `paciente_id` y se protege con Spring Security.
- Allan: `citas_medicas` con entidad `CitaMedica` que guardaba `paciente` como texto, y con protección administrativa temporalmente deshabilitada.

## Ajustes realizados en esta versión

1. Una sola aplicación Spring Boot, Maven y una clase principal: `ClinicaApplication`.
2. Una sola BD `clinica_citas`, una sola tabla `citas`, vinculada con `usuarios` por `paciente_id`.
3. Migramos las vistas y lógica de lista/edición/cancelación/agenda diaria/semanal del trabajo de Allan hacia el paquete `cr.ac.clinica`, reutilizando el servicio `ServicioCitas`.
4. Agregamos `medico` y `CONFIRMADA` para conservar las funcionalidades administrativas; se muestra «Pendiente de asignación» cuando el paciente todavía no tiene médico.
5. Unificamos la disponibilidad mediante una `clave_reserva` única para citas activas; las canceladas dejan esa clave en NULL.
6. Dejamos el campo antiguo `horario_reservado` por compatibilidad con MySQL del proyecto de Massimo. En el arranque se rellenan las claves nuevas y se limpian las reservas antiguas. **Hacé respaldo primero.**
7. Protegemos `/admin/**` con `ROLE_ADMIN`, sin la configuración `permitAll`/CSRF deshabilitada del proyecto de Allan. Los formularios conservan protección CSRF.
8. Añadimos `/api/v1/citas` REST para GET, POST y PATCH y su colección Postman. Postman usa Basic Auth, limitado a la API; el sitio web conserva login por formulario.
9. No se copiaron las citas anteriores de `citas_medicas`: los pacientes de Allan eran texto libre; integrarlas requiere vincularlas con cuentas reales de `usuarios`, para evitar registros equivocados.
10. Se excluyeron archivos privados `.idea` y `target`, y no se distribuyen contraseñas.

## Limitaciones o decisiones que el equipo debe confirmar

- Horarios de atención: quedan como valores provisionales de demostración.
- Los pacientes no seleccionan médico; ADMIN lo asigna. Este es el comportamiento de integración propuesto, no un requisito confirmado por el profesor.
- JWT NO está implementado porque en la explicación del profesor se describió como tema futuro.
- El archivo de `application.properties` mantiene `ddl-auto=update` solo para prácticas; migraciones reales requieren control de cambios.
- Un cambio de horario simultáneo de dos administradores debería probarse con MySQL y concurrencia real.

## Verificaciones hechas y pendientes (12/12/2026)

- [x] Inspección de los dos proyectos y unificación del módulo paciente y administrador.
- [x] `mvn test` ejecutado en IntelliJ: **9/9 tests, BUILD SUCCESS**, ejecución con JDK 27 y compilación destino 21.
- [x] Arranque y uso real con MySQL `clinica_citas_pruebas`.
- [x] Flujo web de paciente y administrador, agendas, asignación/cancelación.
- [x] Postman GET/POST/PATCH y acceso ajeno rechazado.
- [x] Fecha pasada y conflicto de franja horaria rechazados con 400.
- [ ] Volver a ejecutar pruebas en la computadora de Allan con su configuración de MySQL.
- [ ] Confirmar con el equipo/docente los horarios provisionales y requisitos definitivos.
- [ ] Repetir la batería con JDK 21 si la evaluación exige ejecución en esa versión.
- [ ] Para producción: migraciones versionadas, seguridad de credenciales, HTTPS y pruebas de concurrencia.

Los checks documentan escenarios probados, no garantizan cobertura completa ni ausencia de fallos.
