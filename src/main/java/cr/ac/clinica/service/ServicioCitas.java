package cr.ac.clinica.service;

import cr.ac.clinica.model.*;
import cr.ac.clinica.repository.*;
import cr.ac.clinica.web.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.List;

@Service
public class ServicioCitas {
    private final CitaRepository citas;
    private final UsuarioRepository usuarios;
    private final Clock reloj;

    public ServicioCitas(CitaRepository citas, UsuarioRepository usuarios, Clock reloj) {
        this.citas = citas;
        this.usuarios = usuarios;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<Cita> listarPorPaciente(Long pacienteId) {
        return citas.findByPacienteIdOrderByFechaAscHoraAsc(pacienteId);
    }

    @Transactional(readOnly = true)
    public Cita obtenerPropia(Long id, Long pacienteId) {
        return citas.findByIdAndPacienteId(id, pacienteId)
            .orElseThrow(() -> new CitaNoEncontradaException("Cita no encontrada para este paciente"));
    }

    @Transactional
    public Cita solicitar(Long pacienteId, CitaFormulario formulario) {
        validarHorario(formulario.getFecha(), formulario.getHora());
        Usuario paciente = buscarPaciente(pacienteId);
        if (formulario.getMotivo() == null || formulario.getMotivo().isBlank())
            throw new IllegalArgumentException("Indicá el motivo de la cita.");
        Cita cita = new Cita(paciente, formulario.getFecha(), formulario.getHora(),
            formulario.getMotivo(), LocalDateTime.now(reloj));
        comprobarDisponibilidad(cita.getClaveReserva(), null);
        return guardarConControl(cita);
    }

    @Transactional
    public void cancelar(Long citaId, Long pacienteId) {
        Cita cita = obtenerPropia(citaId, pacienteId);
        if (cita.getEstado() == EstadoCita.CANCELADA)
            throw new IllegalArgumentException("La cita ya estaba cancelada.");
        cita.cancelar();
        citas.saveAndFlush(cita);
    }

    // Lógica del módulo administrativo adaptado del trabajo de Allan.
    @Transactional(readOnly = true)
    public List<Cita> listarTodas() { return citas.findAllByOrderByFechaAscHoraAsc(); }

    @Transactional(readOnly = true)
    public Cita obtenerAdministrativa(Long id) {
        return citas.findById(id)
            .orElseThrow(() -> new CitaNoEncontradaException("Cita no encontrada"));
    }

    @Transactional(readOnly = true)
    public CitaAdminFormulario formularioParaEditar(Long id) {
        return CitaAdminFormulario.desde(obtenerAdministrativa(id));
    }

    @Transactional(readOnly = true)
    public List<Cita> agendaDiaria(LocalDate fecha) {
        return citas.findByFechaOrderByHoraAsc(fecha);
    }

    @Transactional(readOnly = true)
    public List<Cita> agendaSemanal(LocalDate fecha) {
        LocalDate lunes = fecha.with(DayOfWeek.MONDAY);
        return citas.findByFechaBetweenOrderByFechaAscHoraAsc(lunes, lunes.plusDays(6));
    }

    @Transactional
    public Cita guardarAdministrativa(Long citaId, CitaAdminFormulario formulario) {
        if (formulario.getEstado() == null) throw new IllegalArgumentException("Indicá el estado de la cita.");
        if (formulario.getFecha() == null || formulario.getHora() == null)
            throw new IllegalArgumentException("Indicá fecha y hora.");
        if (formulario.getMedico() == null || formulario.getMedico().isBlank())
            throw new IllegalArgumentException("Indicá el nombre del médico.");
        if (formulario.getMotivo() == null || formulario.getMotivo().isBlank())
            throw new IllegalArgumentException("Indicá el motivo de la cita.");
        Cita cita = citaId == null ? null : obtenerAdministrativa(citaId);
        if (formulario.getEstado() != EstadoCita.CANCELADA) {
            // Si solo se confirma una solicitud preexistente, la hora puede ser pasada;
            // no permitimos editar/crear citas activas en el pasado.
            validarHorario(formulario.getFecha(), formulario.getHora());
        }
        Usuario paciente = buscarPaciente(formulario.getPacienteId());
        if (cita == null) {
            cita = new Cita(paciente, formulario.getFecha(), formulario.getHora(),
                formulario.getMotivo(), LocalDateTime.now(reloj));
        }
        cita.actualizar(paciente, formulario.getFecha(), formulario.getHora(), formulario.getMotivo(),
            formulario.getMedico(), formulario.getEstado());
        comprobarDisponibilidad(cita.getClaveReserva(), cita.getId());
        return guardarConControl(cita);
    }

    @Transactional
    public void cancelarAdministrativa(Long citaId) {
        Cita cita = obtenerAdministrativa(citaId);
        if (cita.getEstado() == EstadoCita.CANCELADA)
            throw new IllegalArgumentException("La cita ya estaba cancelada.");
        cita.cancelar();
        citas.saveAndFlush(cita);
    }

    // Migra automáticamente las filas existentes del módulo de Massimo.
    // No copia contraseñas ni borra registros.
    @Transactional
    public void normalizarReservasAnteriores() {
        for (Cita cita : citas.findAll()) {
            if (cita.getHorarioReservado() != null ||
                (cita.getEstado() != EstadoCita.CANCELADA && cita.getClaveReserva() == null)) {
                cita.normalizarReservaAnterior();
            }
        }
        citas.flush();
    }

    private Usuario buscarPaciente(Long id) {
        if (id == null) throw new IllegalArgumentException("Seleccioná un paciente.");
        Usuario paciente = usuarios.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
        if (paciente.getRol() != Rol.PACIENTE)
            throw new IllegalArgumentException("El usuario seleccionado no es paciente.");
        return paciente;
    }

    private void comprobarDisponibilidad(String clave, Long citaId) {
        if (clave == null) return; // Las canceladas no ocupan el horario.
        boolean ocupado = citaId == null ? citas.existsByClaveReserva(clave)
            : citas.existsByClaveReservaAndIdNot(clave, citaId);
        if (ocupado) throw new IllegalArgumentException(
            "Ese médico ya tiene una cita activa en ese horario, o hay una solicitud sin asignar.");
    }

    private Cita guardarConControl(Cita cita) {
        try {
            return citas.saveAndFlush(cita);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("El horario acaba de ocuparse. Elegí otro.");
        }
    }

    private void validarHorario(LocalDate fecha, LocalTime hora) {
        ReglasCitas.validarHorario(fecha, hora, LocalDateTime.now(reloj));
    }
}
