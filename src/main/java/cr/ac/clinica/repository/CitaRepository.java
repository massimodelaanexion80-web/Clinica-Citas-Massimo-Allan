package cr.ac.clinica.repository;

import cr.ac.clinica.model.Cita;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findByPacienteIdOrderByFechaAscHoraAsc(Long pacienteId);
    Optional<Cita> findByIdAndPacienteId(Long id, Long pacienteId);
    boolean existsByClaveReserva(String clave);
    boolean existsByClaveReservaAndIdNot(String clave, Long id);

    @EntityGraph(attributePaths = "paciente")
    List<Cita> findAllByOrderByFechaAscHoraAsc();
    @EntityGraph(attributePaths = "paciente")
    List<Cita> findByFechaOrderByHoraAsc(LocalDate fecha);
    @EntityGraph(attributePaths = "paciente")
    List<Cita> findByFechaBetweenOrderByFechaAscHoraAsc(LocalDate desde, LocalDate hasta);
}
