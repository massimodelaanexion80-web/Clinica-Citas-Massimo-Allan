package cr.ac.clinica;

import cr.ac.clinica.model.Cita;
import cr.ac.clinica.model.EstadoCita;
import cr.ac.clinica.model.Rol;
import cr.ac.clinica.model.Usuario;
import cr.ac.clinica.repository.UsuarioRepository;
import cr.ac.clinica.service.ServicioCitas;
import cr.ac.clinica.web.CitaFormulario;
import cr.ac.clinica.web.CitaAdminFormulario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ServicioCitasTest {
    @Autowired private ServicioCitas servicio;
    @Autowired private UsuarioRepository usuarios;

    private Usuario paciente() {
        return usuarios.save(new Usuario("Persona de prueba", UUID.randomUUID() + "@ejemplo.com", "hash-prueba", Rol.PACIENTE));
    }

    private LocalDate fechaHabil() {
        LocalDate fecha = LocalDate.now(ZoneId.of("America/Costa_Rica")).plusDays(1);
        while (fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            fecha = fecha.plusDays(1);
        }
        return fecha;
    }

    private CitaFormulario formulario(LocalDate fecha) {
        CitaFormulario f = new CitaFormulario();
        f.setFecha(fecha);
        f.setHora(LocalTime.of(10, 0));
        f.setMotivo("Consulta general");
        return f;
    }

    @Test
    void permiteSolicitarCitaDisponible() {
        Usuario p = paciente();
        Cita cita = servicio.solicitar(p.getId(), formulario(fechaHabil()));
        assertNotNull(cita.getId());
        assertEquals(EstadoCita.SOLICITADA, cita.getEstado());
        assertEquals(1, servicio.listarPorPaciente(p.getId()).size());
    }

    @Test
    void rechazaDosCitasActivasEnElMismoHorario() {
        Usuario primero = paciente();
        Usuario segundo = paciente();
        servicio.solicitar(primero.getId(), formulario(fechaHabil()));
        assertThrows(IllegalArgumentException.class,
            () -> servicio.solicitar(segundo.getId(), formulario(fechaHabil())));
    }

    @Test
    void citaCanceladaLiberaElHorario() {
        Usuario primero = paciente();
        Usuario segundo = paciente();
        Cita cita = servicio.solicitar(primero.getId(), formulario(fechaHabil()));
        servicio.cancelar(cita.getId(), primero.getId());
        assertEquals(EstadoCita.CANCELADA, cita.getEstado());
        assertDoesNotThrow(() -> servicio.solicitar(segundo.getId(), formulario(fechaHabil())));
    }

    @Test
    void unPacienteNoPuedeCancelarLaCitaDeOtro() {
        Usuario primero = paciente();
        Usuario segundo = paciente();
        Cita cita = servicio.solicitar(primero.getId(), formulario(fechaHabil()));
        assertThrows(IllegalArgumentException.class, () -> servicio.cancelar(cita.getId(), segundo.getId()));
    }

    private CitaAdminFormulario formularioAdmin(Usuario usuario, LocalDate fecha, String medico) {
        CitaAdminFormulario f = new CitaAdminFormulario();
        f.setPacienteId(usuario.getId());
        f.setFecha(fecha);
        f.setHora(LocalTime.of(10, 0));
        f.setMedico(medico);
        f.setMotivo("Consulta general");
        f.setEstado(EstadoCita.CONFIRMADA);
        return f;
    }

    @Test
    void noPermiteDobleReservaDelMismoMedico() {
        Usuario p1 = paciente();
        Usuario p2 = paciente();
        servicio.guardarAdministrativa(null, formularioAdmin(p1, fechaHabil(), "Dra. Ana"));
        assertThrows(IllegalArgumentException.class,
            () -> servicio.guardarAdministrativa(null, formularioAdmin(p2, fechaHabil(), " dra.  ana ")));
    }

    @Test
    void permiteDosMedicosDistintosEnElMismoHorario() {
        Usuario p1 = paciente();
        Usuario p2 = paciente();
        servicio.guardarAdministrativa(null, formularioAdmin(p1, fechaHabil(), "Dra. Ana"));
        assertDoesNotThrow(() -> servicio.guardarAdministrativa(null,
            formularioAdmin(p2, fechaHabil(), "Dr. Luis")));
    }

    @Test
    void administradorYPacienteVenLaMismaCita() {
        Usuario p = paciente();
        Cita cita = servicio.solicitar(p.getId(), formulario(fechaHabil()));
        CitaAdminFormulario edicion = formularioAdmin(p, fechaHabil(), "Dra. Ana");
        servicio.guardarAdministrativa(cita.getId(), edicion);
        assertEquals("Dra. Ana", servicio.obtenerPropia(cita.getId(), p.getId()).getMedico());
        assertTrue(servicio.listarTodas().stream().anyMatch(c -> c.getId().equals(cita.getId())));
    }

    @Test
    void noPermiteCitasEnSabado() {
        Usuario p = paciente();
        LocalDate sabado = fechaHabil();
        while (sabado.getDayOfWeek() != DayOfWeek.SATURDAY) sabado = sabado.plusDays(1);
        LocalDate fechaSabado = sabado;
        assertThrows(IllegalArgumentException.class,
            () -> servicio.solicitar(p.getId(), formulario(fechaSabado)));
    }

    @Test
    void rechazaFechasPasadas() {
        Usuario p = paciente();
        assertThrows(IllegalArgumentException.class,
            () -> servicio.solicitar(p.getId(), formulario(LocalDate.now(ZoneId.of("America/Costa_Rica")).minusDays(1))));
    }
}
