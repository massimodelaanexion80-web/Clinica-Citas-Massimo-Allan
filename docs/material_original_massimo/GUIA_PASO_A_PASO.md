# Guía de estudio y explicación — Massimo

Este material está pensado para un **estudiante de cuarto trimestre**. Lo más importante es que entiendas qué hiciste y cómo se conectan las partes del programa.

## 1. ¿Qué hace nuestro proyecto?

Se trata de una página web para una clínica. Un paciente crea su cuenta, ingresa, solicita una cita y puede verla o cancelarla. Allan hará después la parte del administrador y las agendas.

**Flujo fácil de recordar:**

```text
Persona en el navegador
       ↓
Página HTML (Thymeleaf)
       ↓
Controller (recibe una petición)
       ↓
Service (comprueba las reglas)
       ↓
Repository (consulta o guarda)
       ↓
MySQL (conserva los datos)
```

No tenés que saber todos los detalles internos de Spring para entender este recorrido.

## 2. Las tecnologías

| Tecnología | ¿Para qué sirve? | Ejemplo en nuestro proyecto |
|---|---|---|
| Java | Lenguaje en que programamos | Las clases `Usuario` y `Cita` |
| Spring Boot | Facilita crear el servidor web | Ejecuta `ClinicaApplication` |
| Thymeleaf | Une HTML con los datos de Java | Muestra la lista de citas en `citas.html` |
| Spring Data JPA | Convierte clases en registros de base de datos | `UsuarioRepository` y `CitaRepository` |
| MySQL | Almacena datos para conservarlos | Tablas `usuarios` y `citas` |
| Spring Security | Login, claves protegidas, permisos | Solo PACIENTE entra a `/paciente/**` |
| Maven | Descarga y organiza librerías | Archivo `pom.xml` |

## 3. Archivos, uno por uno

### `pom.xml`

Dice qué herramientas necesita la aplicación (Spring Web MVC, Thymeleaf, JPA, Security, Validation, MySQL). Maven las descarga y administra las versiones.

**Así lo diría:** «Aquí configuramos las dependencias para no tener que programar desde cero el servidor web, el login o la conexión a la base de datos».

### `ClinicaApplication.java`

Tiene el método `main`. Cuando lo ejecutás, Spring Boot inicia el servidor. La anotación `@SpringBootApplication` le indica que debe preparar los componentes del proyecto.

### `model/Usuario.java`

Representa cada usuario registrado. Tiene un identificador, nombre, correo, contraseña protegida y rol. `@Entity` indica que JPA guarda esa clase en MySQL como tabla.

`Rol.java` define dos valores: `PACIENTE` y `ADMIN`. No hay formulario público para registrarse como administrador, porque sería inseguro.

**¿Por qué no hay una clase Paciente aparte?** La consigna pide un sistema básico. Por ahora un usuario con rol `PACIENTE` es suficiente. Si el profesor pide historial clínico o datos médicos, habría que analizar otras entidades.

### `model/Cita.java`

Representa una cita. Contiene un paciente asociado, fecha, hora, motivo, estado y fecha de creación. `@ManyToOne` indica que muchas citas pueden pertenecer a un mismo usuario.

`EstadoCita.java` contiene `SOLICITADA` y `CANCELADA`. No se inventó un estado de aprobación administrativa, porque no aparece en la imagen.

`horarioReservado` evita duplicaciones: cuando la cita está solicitada guarda fecha/hora; al cancelarla queda vacío. La base de datos no acepta dos reservas activas con el mismo horario.

### `repository/UsuarioRepository.java` y `CitaRepository.java`

Son interfaces que extienden `JpaRepository`. Nos permiten guardar, buscar y listar sin escribir todo el SQL manualmente.

Ejemplo:

```java
boolean existsByCorreo(String correo);
```

Spring Data entiende el nombre y consulta si hay un usuario con ese correo.

### `web/RegistroFormulario.java` y `CitaFormulario.java`

Contienen los datos ingresados en formularios y anotaciones como `@NotBlank`, `@NotNull`, `@Email` o `@Size`. Evitan recibir datos vacíos o demasiado largos.

### `controller/AccesoController.java`

Se encarga de mostrar `/registro`, recibir la información enviada y guardar usuarios con rol PACIENTE. También muestra la página de login, pero **el inicio de sesión en sí lo verifica Spring Security**.

Ejemplo de código:

```java
@PostMapping("/registro")
public String registrar(@Valid @ModelAttribute RegistroFormulario formulario,
                        BindingResult errores) {
    // Revisa el formulario y crea el usuario.
}
```

- `@PostMapping`: recibe lo que se envió desde el formulario.
- `@Valid`: revisa las reglas del formulario.
- `BindingResult`: permite mostrar errores en pantalla.
- `PasswordEncoder`: transforma la contraseña en un hash BCrypt; no la guardamos tal cual.

### `config/ConfiguracionSeguridad.java`

Decide qué rutas puede visitar cada rol. Un paciente no puede entrar a `/admin`, y un administrador no obtiene acceso automático a las rutas exclusivas del paciente.

### `controller/PacienteController.java`

Conecta las pantallas con la lógica: muestra las citas del usuario conectado, recibe solicitudes de citas y recibe la orden de cancelar. No confía en un ID de paciente enviado en un formulario: obtiene la identidad desde la sesión activa.

### `service/ServicioCitas.java`

Aquí está la lógica más importante de nuestra parte:

1. Comprueba que fecha y hora existan.
2. Confirma que la fecha sea futura.
3. Comprueba día y horario permitido.
4. Verifica si la franja está ocupada.
5. Crea la cita y la guarda.

Para cancelar, busca una cita que pertenezca **a ese paciente** y cambia su estado a `CANCELADA`.

`@Transactional` indica que un conjunto de operaciones de base de datos funciona como una transacción. El método `saveAndFlush` envía el guardado para que MySQL aplique el índice único de la reserva.

### `templates/*.html` y `static/css/estilos.css`

HTML dibuja las pantallas; CSS cambia su apariencia. Thymeleaf usa atributos como `th:each` para mostrar cada cita y `th:text` para colocar valores sin construir HTML concatenando cadenas.

## 4. Ejemplo completo: solicitar una cita

Imaginá que una persona ficticia ingresa para pedir una cita un lunes a las 10:00 a. m.

1. El formulario `cita-nueva.html` envía la fecha, hora y motivo.
2. `PacienteController.crear()` recibe esos datos y busca al usuario conectado.
3. `ServicioCitas.solicitar()` valida si la fecha es futura y el horario es permitido.
4. `CitaRepository` comprueba que ese horario no tenga otra cita activa.
5. Se crea un objeto `Cita`, se guarda en MySQL y se vuelve a la lista de citas.
6. Si ya estaba ocupado, se muestra un mensaje en el formulario y no se guarda.

## 5. ¿Por qué la cancelación es segura?

Un paciente podría intentar cambiar la URL para cancelar una cita de otra persona. Nuestro método no busca solamente por el número de cita; busca por **ID de cita e ID del paciente autenticado**.

```java
citas.findByIdAndPacienteId(citaId, pacienteId);
```

Si la cita pertenece a alguien más, la consulta no devuelve resultados y se rechaza la operación.

## 6. Cinco preguntas que podrían hacerte

**1. ¿Por qué usaste Spring Boot?** Porque nos permite crear una aplicación web en Java y separar responsabilidades entre controlador, servicio y acceso a la base de datos.

**2. ¿Para qué sirve `@Entity`?** Para indicar que una clase representa información que JPA puede guardar en una tabla.

**3. ¿Qué diferencia hay entre Controller y Service?** El controlador atiende lo que llega de la web; el servicio contiene las reglas para realizar la operación.

**4. ¿Por qué BCrypt?** Porque guarda un hash de la contraseña en vez de dejarla legible en MySQL.

**5. ¿Qué hace el sistema cuando dos pacientes eligen la misma hora?** Verifica la disponibilidad y MySQL mantiene una restricción única sobre el horario activo; solo una reserva puede ocupar esa franja.

## 7. Guion sencillo para el video (adaptalo a tu manera)

> Buenas, soy Massimo y en este proyecto de gestión de citas médicas me encargué de la parte de pacientes. Trabajamos con Java, Spring Boot y MySQL.
>
> Primero desarrollé el registro e inicio de sesión. Los pacientes pueden crear una cuenta, y las contraseñas se guardan protegidas. Para los permisos utilizamos dos roles: paciente y administrador.
>
> Después desarrollé el módulo para solicitar citas. El sistema valida que la fecha sea futura y que el horario esté disponible. Si otro paciente ya reservó ese espacio, no permite reservarlo de nuevo.
>
> El usuario puede ver únicamente sus propias citas y cancelarlas. La cancelación conserva el registro y libera el horario.
>
> El proyecto está organizado en modelos, repositorios, servicios y controladores. Esto nos ayuda a mantener el código más ordenado y facilitar la integración con el panel administrativo que desarrolla mi compañero.

**No lo leas como robot.** Abrí los archivos, señalá los métodos y mostrá una reserva real con datos de prueba. No afirmés que probaste una función que todavía no verificaste en tu computadora.

## 8. Qué NO decir en el video

- No digás «implementé yo el panel de administración» si lo hizo Allan.
- No digás que la clínica tiene varios médicos: esa funcionalidad no está en nuestro módulo.
- No digás que se trata de un software listo para utilizar con pacientes reales.
- No digás que las pruebas pasaron hasta que realmente ejecutes `mvn test` y veás sus resultados.
