package cr.ac.clinica.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "citas", indexes = {
    @Index(name = "idx_cita_fecha", columnList = "fecha,hora"),
    @Index(name = "idx_cita_paciente", columnList = "paciente_id")
})
public class Cita {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Usuario paciente;

    @Column(nullable = false)
    private LocalDate fecha;
    @Column(nullable = false)
    private LocalTime hora;
    @Column(nullable = false, length = 200)
    private String motivo;
    @Column(length = 100)
    private String medico;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCita estado = EstadoCita.SOLICITADA;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    // Compatibilidad con la primera versión de la tabla citas.
    // Las nuevas citas dejan esta columna vacía. No eliminar sin migración.
    @Column(name = "horario_reservado")
    private LocalDateTime horarioReservado;

    // UNIQUE evita dos citas activas del mismo médico, fecha y hora.
    // Las canceladas liberan la clave (NULL).
    @Column(name = "clave_reserva", unique = true, length = 180)
    private String claveReserva;

    protected Cita() { }

    public Cita(Usuario paciente, LocalDate fecha, LocalTime hora, String motivo,
                LocalDateTime fechaCreacion) {
        this.paciente = paciente;
        this.fechaCreacion = fechaCreacion;
        actualizar(paciente, fecha, hora, motivo, null, EstadoCita.SOLICITADA);
    }

    // Un paciente solicita sin médico; el administrador podrá asignarlo después.
    // Mientras no tenga médico, solo puede existir una solicitud por horario.
    public void actualizar(Usuario paciente, LocalDate fecha, LocalTime hora,
                           String motivo, String medico, EstadoCita estado) {
        this.paciente = paciente;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo.trim();
        this.medico = (medico == null || medico.isBlank()) ? null : medico.trim();
        this.estado = estado;
        this.claveReserva = generarClave();
        this.horarioReservado = null;
    }

    public void cancelar() {
        this.estado = EstadoCita.CANCELADA;
        this.claveReserva = null;
        this.horarioReservado = null;
    }

    public void normalizarReservaAnterior() {
        this.claveReserva = generarClave();
        this.horarioReservado = null;
    }

    private String generarClave() {
        return ReglasCitas.claveReserva(fecha, hora, medico, estado);
    }

    public Long getId() { return id; }
    public Usuario getPaciente() { return paciente; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHora() { return hora; }
    public String getMotivo() { return motivo; }
    public String getMedico() { return medico; }
    public EstadoCita getEstado() { return estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getHorarioReservado() { return horarioReservado; }
    public String getClaveReserva() { return claveReserva; }
}
