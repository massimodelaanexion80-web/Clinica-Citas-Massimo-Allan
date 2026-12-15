package cr.ac.clinica.web;

import cr.ac.clinica.model.Cita;
import cr.ac.clinica.model.EstadoCita;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalTime;

public class CitaAdminFormulario {
    @NotNull(message = "Seleccioná un paciente registrado")
    private Long pacienteId;
    @NotBlank(message = "Indicá el médico")
    @Size(max = 100)
    private String medico;
    @NotNull(message = "Indicá la fecha")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;
    @NotNull(message = "Indicá la hora")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime hora;
    @NotBlank(message = "Indicá el motivo")
    @Size(max = 200)
    private String motivo;
    @NotNull(message = "Indicá el estado")
    private EstadoCita estado = EstadoCita.CONFIRMADA;

    public static CitaAdminFormulario desde(Cita cita) {
        CitaAdminFormulario f = new CitaAdminFormulario();
        f.pacienteId = cita.getPaciente().getId();
        f.medico = cita.getMedico();
        f.fecha = cita.getFecha();
        f.hora = cita.getHora();
        f.motivo = cita.getMotivo();
        f.estado = cita.getEstado();
        return f;
    }
    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
    public String getMedico() { return medico; }
    public void setMedico(String medico) { this.medico = medico; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public EstadoCita getEstado() { return estado; }
    public void setEstado(EstadoCita estado) { this.estado = estado; }
}
