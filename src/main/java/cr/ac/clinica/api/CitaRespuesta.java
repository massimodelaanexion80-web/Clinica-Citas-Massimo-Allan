package cr.ac.clinica.api;

import cr.ac.clinica.model.Cita;
import cr.ac.clinica.model.EstadoCita;
import java.time.LocalDate;
import java.time.LocalTime;

// DTO: expone solo datos de la cita, nunca contraseñas ni entidades enteras.
public record CitaRespuesta(Long id, LocalDate fecha, LocalTime hora, String motivo,
                            String medico, EstadoCita estado) {
    public static CitaRespuesta desde(Cita cita) {
        return new CitaRespuesta(cita.getId(), cita.getFecha(), cita.getHora(),
            cita.getMotivo(), cita.getMedico(), cita.getEstado());
    }
}
