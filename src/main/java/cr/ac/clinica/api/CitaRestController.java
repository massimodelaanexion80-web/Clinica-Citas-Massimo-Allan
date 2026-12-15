package cr.ac.clinica.api;

import cr.ac.clinica.model.Usuario;
import cr.ac.clinica.repository.UsuarioRepository;
import cr.ac.clinica.service.ServicioCitas;
import cr.ac.clinica.web.CitaFormulario;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/citas")
public class CitaRestController {
    private final ServicioCitas servicio;
    private final UsuarioRepository usuarios;

    public CitaRestController(ServicioCitas servicio, UsuarioRepository usuarios) {
        this.servicio = servicio;
        this.usuarios = usuarios;
    }

    private Long idPaciente(Authentication auth) {
        Usuario usuario = usuarios.findByCorreo(auth.getName())
            .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        return usuario.getId();
    }

    @GetMapping
    public List<CitaRespuesta> listar(Authentication auth) {
        return servicio.listarPorPaciente(idPaciente(auth)).stream().map(CitaRespuesta::desde).toList();
    }

    @GetMapping("/{id}")
    public CitaRespuesta buscar(@PathVariable Long id, Authentication auth) {
        return CitaRespuesta.desde(servicio.obtenerPropia(id, idPaciente(auth)));
    }

    @PostMapping
    public ResponseEntity<CitaRespuesta> crear(@Valid @RequestBody CitaFormulario formulario,
                                                Authentication auth) {
        CitaRespuesta respuesta = CitaRespuesta.desde(servicio.solicitar(idPaciente(auth), formulario));
        return ResponseEntity.created(URI.create("/api/v1/citas/" + respuesta.id())).body(respuesta);
    }

    // Solo se permite cancelar una cita propia, nunca cambiar fechas/propietarios desde la API.
    @PatchMapping("/{id}")
    public CitaRespuesta cambiarEstado(@PathVariable Long id,
                                        @Valid @RequestBody CambioEstadoPeticion peticion,
                                        Authentication auth) {
        if (peticion.estado() != cr.ac.clinica.model.EstadoCita.CANCELADA) {
            throw new IllegalArgumentException("Solo se permite actualizar el estado a CANCELADA.");
        }
        Long pacienteId = idPaciente(auth);
        servicio.cancelar(id, pacienteId);
        return CitaRespuesta.desde(servicio.obtenerPropia(id, pacienteId));
    }
}
