# Plan de trabajo de Massimo — en 4 sesiones

La idea es **entender y escribir tu código**, no memorizar 20 archivos de golpe. El ZIP ya trae una versión de referencia de la parte del paciente. Podés usarla como base o ir copiando cada archivo en un proyecto nuevo, siguiendo este orden.

## Sesión 1. Preparar el proyecto y la base

**Meta:** ejecutar la aplicación conectada a MySQL.

- [ ] Crear la base desde `base_datos.sql`.
- [ ] Abrir `pom.xml` en IntelliJ y verificar Java 21.
- [ ] Configurar `DB_USER` y `DB_PASSWORD`.
- [ ] Ejecutar `ClinicaApplication.java`.
- [ ] Confirmar en Workbench que aparecieron las tablas `usuarios` y `citas`.

**Explicación que debés saber:** `pom.xml` instala las dependencias; `application.properties` indica cómo conectarse; las entidades Java representan tablas mediante JPA.

## Sesión 2. Registro e inicio de sesión

**Meta:** crear un paciente ficticio y entrar con su cuenta.

- [ ] Leer `model/Usuario.java` y `model/Rol.java`.
- [ ] Leer `web/RegistroFormulario.java`.
- [ ] Leer `controller/AccesoController.java`.
- [ ] Leer `config/ConfiguracionSeguridad.java`.
- [ ] Probar registro correcto, correo duplicado y contraseña equivocada.

**Explicación clave:** Spring Security compara la clave ingresada con el hash BCrypt guardado. Solo se puede registrar el rol PACIENTE por la página pública.

## Sesión 3. Citas

**Meta:** hacer una solicitud válida, bloquear doble reserva y cancelar.

- [ ] Leer `model/Cita.java` y `model/EstadoCita.java`.
- [ ] Leer `repository/CitaRepository.java`.
- [ ] Leer `service/ServicioCitas.java`.
- [ ] Leer `controller/PacienteController.java`.
- [ ] Probar fecha pasada, fin de semana, dos reservas iguales y cancelación.

**Explicación clave:** el controlador recibe el formulario; el servicio revisa reglas; el repositorio guarda o consulta MySQL.

## Sesión 4. Pantallas y defensa

**Meta:** recorrer la aplicación y explicar el funcionamiento sin leer literalmente el código.

- [ ] Leer `templates/registro.html`, `login.html`, `citas.html`, `cita-nueva.html`.
- [ ] Leer `GUIA_PASO_A_PASO.md` (sobre todo el guion).
- [ ] Ejecutar pruebas `mvn clean test`.
- [ ] Grabar ensayo corto demostrando registro, login, reservar y cancelar.
- [ ] Compartir con Allan el documento `INTEGRACION_ALAN.md`.

## ¿Cómo sé que mi parte está terminada?

Cuando los formularios funcionan, la información queda guardada en MySQL después de cerrar y volver a abrir la aplicación, no hay citas duplicadas en el mismo horario, un paciente no puede cancelar citas ajenas y podés explicar los archivos principales con seguridad. La integración de la agenda de Allan queda para después.
