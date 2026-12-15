package cr.ac.clinica.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Locale;

// Reglas reutilizadas por el portal de pacientes y la administración.
public final class ReglasCitas {
    private ReglasCitas() { }

    public static void validarHorario(LocalDate fecha, LocalTime hora, LocalDateTime ahora) {
        if (fecha == null || hora == null)
            throw new IllegalArgumentException("Indicá fecha y hora.");
        if (!LocalDateTime.of(fecha, hora).isAfter(ahora))
            throw new IllegalArgumentException("La cita debe ser futura.");
        if (fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY)
            throw new IllegalArgumentException("Solo se atiende de lunes a viernes.");
        if (hora.isBefore(LocalTime.of(8, 0)) || !hora.isBefore(LocalTime.of(17, 0)) ||
            hora.getMinute() % 30 != 0 || hora.getSecond() != 0)
            throw new IllegalArgumentException("Horario de 8:00 a 16:30, cada 30 minutos.");
    }

    public static String claveReserva(LocalDate fecha, LocalTime hora, String medico, EstadoCita estado) {
        if (estado == EstadoCita.CANCELADA) return null;
        String profesional = medico == null || medico.isBlank() ? "SIN_ASIGNAR"
            : medico.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        return fecha + "|" + hora + "|" + profesional;
    }
}
