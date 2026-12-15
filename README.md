# Sistema de Gestión de Citas Médicas - Versión integrada (Massimo + Allan)

Proyecto académico Web 2, Java 21, Spring Boot 4.1.3, MySQL, Spring MVC, JPA, Spring Security y Thymeleaf.

## ¿Qué integra?

- **Portal de Massimo:** registro, login, rol PACIENTE, solicitud/consulta/cancelación de citas propias.
- **Módulo de Allan (adaptado):** panel administrativo, alta/edición/cancelación de citas, agenda diaria y semanal, validación por médico.
- **API REST:** GET, POST y PATCH en `/api/v1/citas`; colección Postman incluida.
- **UNA sola base y tabla de citas:** `clinica_citas`.`citas` relacionada con `usuarios`.

## Requisitos para empezar

IntelliJ IDEA con JDK 21, MySQL Server y MySQL Workbench. El proyecto usa Maven (`pom.xml`).

### 1. Hacer respaldo ANTES de usarlo con tus datos existentes

En MySQL Workbench: **Server > Data Export** > seleccioná `clinica_citas` > Export to Self-Contained File > Start Export.

La configuración `spring.jpa.hibernate.ddl-auto=update` adapta tablas durante el desarrollo, **pero no es sustituto de un respaldo ni de una migración de producción**. El proyecto contiene un paso automático de compatibilidad para `horario_reservado`, pero probalo primero con una copia.

### 2. Preparar MySQL

Ejecutá `sql/crear_bd.sql` en Workbench. No necesitás crear `usuarios` o `citas` a mano: Hibernate las prepara en el primer inicio.

La versión de Allan usaba otra base (`citas_medicas`) y una tabla aparte de citas. **Sus registros de prueba no se importan automáticamente**, porque no tienen vínculo seguro con la cuenta real del paciente. Si querés recuperarlos, registrá primero a los pacientes correspondientes y cargá manualmente esas citas desde el panel administrativo (o prepará una migración con IDs revisados).

### 3. Variables de entorno en IntelliJ

En **Run > Edit Configurations... > Environment variables**, configurá al menos:

| Variable | Para qué sirve |
|---|---|
| `DB_PASSWORD` | Contraseña de tu usuario local de MySQL |
| `DB_USER` | Por defecto `root` (solo en desarrollo local) |
| `DB_URL` | Por defecto `jdbc:mysql://localhost:3306/clinica_citas` |
| `CLINICA_ADMIN_EMAIL` | Correo NUEVO para crear una cuenta administradora de demostración |
| `CLINICA_ADMIN_PASSWORD` | Contraseña del administrador, mínimo ocho caracteres |

**No subás las contraseñas a GitHub ni las enviés en capturas o por WhatsApp.** La cuenta ADMIN solo se crea la primera vez si el correo todavía no existe. Si ya hay una cuenta PACIENTE con ese correo, usá otro correo para el ADMIN.

En una instalación real deberías configurar un usuario MySQL distinto de `root`, con permisos limitados.

### 4. Ejecutar la aplicación

Abrí la carpeta que tiene `pom.xml` con IntelliJ, esperá a que Maven cargue e iniciá `cr.ac.clinica.ClinicaApplication`.

- Registro: `http://localhost:8080/registro`
- Login: `http://localhost:8080/login`
- Portal de paciente: `http://localhost:8080/paciente/citas`
- Administración: `http://localhost:8080/admin/citas`
- Agenda diaria: `http://localhost:8080/admin/citas/agenda`
- Agenda semanal: `http://localhost:8080/admin/citas/agenda/semanal`

Los usuarios PACIENTE no pueden entrar al módulo ADMIN. Los formularios HTML conservan la protección CSRF de Spring Security.

### 5. API REST / Postman

Importá `postman/Clinica_Citas_REST.postman_collection.json` y `postman/Clinica_Citas_Local.postman_environment.json`.

Seleccioná el ambiente local e ingresá en Postman el correo y la contraseña **de una cuenta de paciente registrada**, no la contraseña de MySQL. La colección usa HTTP Basic **solo en `/api/v1/**`**, sin cookies/sesión; la seguridad del sitio web sigue con login + CSRF. Usá solo `localhost` en HTTP; en un despliegue real las credenciales Basic requieren HTTPS.

Definí manualmente `fecha_cita` con una fecha futura de lunes a viernes (en la plantilla está vacía para evitar fechas vencidas). Orden de prueba:

1. GET `/api/v1/citas` -> lista JSON y HTTP 200.
2. POST `/api/v1/citas` con `fecha`, `hora`, `motivo` -> HTTP 201, nueva `cita_id`.
3. GET `/api/v1/citas/{{cita_id}}` -> HTTP 200.
4. PATCH `/api/v1/citas/{{cita_id}}` con `{"estado":"CANCELADA"}` -> HTTP 200.
5. Revisá en Workbench que la fila tenga `estado = CANCELADA`.

API paciente solo permite consultar y modificar **sus propias** citas; no permite reasignar propietario ni elevar roles. Un intento sin credenciales debe responder 401. Citas de otro usuario no se revelan.

### 6. Reglas de disponibilidad

- Solicitudes sin médico: como todavía no hay un médico asignado, solo puede reservarse una solicitud por franja horaria.
- Asignaciones médicas: cuando ADMIN asigna un médico, se bloquea la misma combinación médico/fecha/hora, pero se pueden reservar médicos distintos en el mismo horario.
- Las citas CANCELADAS liberan el horario. El historial se conserva.
- Horario **provisional de demostración**: lunes a viernes, 08:00-16:30, cada 30 minutos. Se rechazan citas activas pasadas.

Estos horarios no estaban fijados por el profesor: deben confirmarse con el equipo antes de la entrega.

### 7. Pruebas automatizadas

En IntelliJ, abrí el panel Maven y ejecutá **Lifecycle > test** o en una terminal con Maven instalado:

```bash
mvn test
```

Los tests JUnit usan H2 en memoria, sin alterar MySQL. Incluyen reserva, cancelación, acceso a cita ajena, validación de fechas, reserva por médico e integración del listado de pacientes y ADMIN.

**Resultados comprobados por Massimo el 12/12/2026:** Maven ejecutó `ServicioCitasTest`: **9 pruebas, 0 fallos, 0 errores, 0 omitidas, BUILD SUCCESS**. Se compiló con destino Java 21, pero la ejecución de pruebas utilizó JDK 27; repetir con JDK 21 si el docente lo exige. También se probó el arranque real con MySQL en la base local `clinica_citas_pruebas`, junto con flujos web de PACIENTE y ADMIN, y GET/POST/PATCH en Postman. En este paquete consolidado **no se ejecutó otra vez Maven**: la evidencia corresponde al proyecto original probado en IntelliJ. Ver `docs/COMPROBACIONES_REALIZADAS.md`.

### 8. Entrega y precauciones

- Este ZIP de entrega excluye `.idea`, `target` y exportaciones redundantes de Postman. No contiene contraseñas en la configuración del proyecto ni en la plantilla de ambiente; revisá tus valores antes de exportarlos de Postman.
- **No utilicés los antiguos ZIP de ambos compañeros como aplicación final**, pues tienen tablas/seguridad distintas. Usá esta carpeta integrada.
- Antes de grabar el video: iniciar sesión como paciente, registrar/cancelar cita, iniciar sesión como administrador, revisar ambas agendas, hacer POST/GET/PATCH en Postman y verificar SQL.
- Documentación: `docs/DEFENSA_MASSIMO.md` y `docs/CAMBIOS_E_INTEGRACION.md`.

## Estructura del ZIP consolidado

El ZIP original recibido contenía una carpeta del proyecto dentro de otra carpeta idéntica y archivos de compilación `target` y configuración `.idea`. Este paquete contiene **una sola carpeta raíz del proyecto**, con `pom.xml` directamente dentro. Abrí esa carpeta en IntelliJ. No se cambió el código Java de la aplicación.

Para pruebas separadas de dos pacientes en Postman, agregá opcionalmente `paciente_correo2` y `paciente_password2` (tipo secret) en tu ambiente local. Comprobá primero que la segunda cuenta obtiene `200` en `GET /api/v1/citas` antes de evaluar acceso a citas ajenas.
