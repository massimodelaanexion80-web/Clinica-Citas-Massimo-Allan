# Acuerdo para integrar el trabajo de Massimo y Allan

## Qué desarrolla cada uno

**Massimo**: registro de pacientes, login/logout, permisos de roles, solicitar/cancelar citas propias, ver sus propias citas y validación básica de fecha/hora.

**Allan**: panel de administrador, consulta de todas las citas, agenda diaria y semanal, administración de solicitudes y gestión de horarios/disponibilidad.

**Ambos**: decidir reglas de negocio con el profesor, usar las mismas tablas, realizar pruebas y grabar una presentación coherente.

## Un solo proyecto y una sola base de datos

**No hacer dos proyectos Spring independientes para unirlos al final.** Idealmente, subir esta carpeta inicial a un repositorio GitHub compartido. Allan crea su rama y agrega su parte a la misma aplicación.

**Puntos que Allan debe reutilizar:**

- `cr.ac.clinica.model.Usuario`: `id`, `nombre`, `correo`, `contrasenaHash`, `rol`.
- `cr.ac.clinica.model.Rol`: `PACIENTE`, `ADMIN`.
- `cr.ac.clinica.model.Cita`: `id`, `paciente`, `fecha`, `hora`, `motivo`, `estado`, `fechaCreacion`, `horarioReservado`.
- `cr.ac.clinica.model.EstadoCita`: `SOLICITADA`, `CANCELADA`.
- `UsuarioRepository`, `CitaRepository`: repositorios Spring Data JPA compartidos.
- `ConfiguracionSeguridad`: `/paciente/**` y `/admin/**` según rol. No programar otro login ni un segundo sistema de usuarios.

### Regla de horarios reservados

`Cita.horarioReservado` es un `LocalDateTime` que se copia de la fecha/hora cuando una cita está solicitada. Tiene restricción `UNIQUE` en la base. Al cancelar la cita, se pone en `null`: así el espacio se puede reservar de nuevo y el historial queda guardado.

**Importante:** el campo es una solución **provisional para un consultorio único**. Si el profesor requiere varios médicos atendiendo a la misma hora, Allan y Massimo deberán acordar modificar la regla y la clave única (por médico + fecha/hora). ¡No cambiar unilateralmente el esquema!

## Métodos de repositorio ya incluidos

```java
List<Cita> findByFechaOrderByHoraAsc(LocalDate fecha);
List<Cita> findByFechaBetweenOrderByFechaAscHoraAsc(LocalDate desde, LocalDate hasta);
boolean existsByFechaAndHoraAndEstado(LocalDate fecha, LocalTime hora, EstadoCita estado);
```

**Se usan así:** una fecha para la agenda diaria, un rango de fechas para la semanal y el tercer método para comprobar una franja ocupada.

## Rutas para evitar conflictos

| Dirección | Encargado | Función |
|---|---|---|
| `/registro` | Massimo | Registro público (solo pacientes) |
| `/login` | Massimo | Entrada al sistema |
| `/paciente/citas` | Massimo | Citas del usuario conectado |
| `/paciente/citas/nueva` | Massimo | Formulario de solicitud |
| `POST /paciente/citas` | Massimo | Guardar la solicitud |
| `POST /paciente/citas/{id}/cancelar` | Massimo | Cancelar una cita propia |
| `/admin` | Allan | Panel administrativo (hoy pantalla provisional) |
| `/admin/agenda` | Allan | Agenda diaria y semanal (ruta sugerida) |
| `/admin/citas` | Allan | Gestión administrativa (ruta sugerida) |

Allan reemplazará `AdminController.java` y `admin-pendiente.html` cuando construya su interfaz; lo demás permanece igual.

## GitHub, sencillo

1. Crear un repositorio privado o compartido del equipo.
2. Subir la base del proyecto sin contraseñas.
3. Massimo trabaja en `feature/massimo-pacientes` y Allan en `feature/allan-admin`.
4. Antes de integrar: `git pull`, revisar conflictos y abrir PR hacia `main`.
5. Probar conjuntamente: registro, login, crear cita, cancelarla, agenda, y cambios administrativos.

## Por confirmar

- Horario real del consultorio, duración de citas y si existen médicos específicos.
- Si el administrador debe aprobar o rechazar una solicitud (no aparece en la imagen).
- Versión de Java/Spring Boot permitida y características del video final.
- Cualquier rúbrica o validación adicional que haya indicado el profesor.
