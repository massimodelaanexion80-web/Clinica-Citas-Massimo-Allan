package cr.ac.clinica.controller;

import cr.ac.clinica.model.Usuario;
import cr.ac.clinica.repository.UsuarioRepository;
import cr.ac.clinica.service.ServicioCitas;
import cr.ac.clinica.web.CitaFormulario;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.Clock;
import java.time.LocalDate;

@Controller
@RequestMapping("/paciente")
public class PacienteController {
    private final UsuarioRepository usuarios;
    private final ServicioCitas servicio;
    private final Clock reloj;

    public PacienteController(UsuarioRepository usuarios, ServicioCitas servicio, Clock reloj) {
        this.usuarios = usuarios;
        this.servicio = servicio;
        this.reloj = reloj;
    }

    private Usuario usuarioActual(Authentication auth) {
        return usuarios.findByCorreo(auth.getName())
            .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    @GetMapping("/citas")
    public String citas(Model modelo, Authentication auth) {
        Usuario usuario = usuarioActual(auth);
        modelo.addAttribute("usuario", usuario);
        modelo.addAttribute("citas", servicio.listarPorPaciente(usuario.getId()));
        return "citas";
    }

    @GetMapping("/citas/nueva")
    public String nueva(Model modelo) {
        modelo.addAttribute("citaFormulario", new CitaFormulario());
        modelo.addAttribute("fechaMinima", LocalDate.now(reloj));
        return "cita-nueva";
    }

    @PostMapping("/citas")
    public String crear(@Valid @ModelAttribute CitaFormulario citaFormulario, BindingResult errores,
                        Model modelo, Authentication auth, RedirectAttributes redireccion) {
        if (!errores.hasErrors()) {
            try {
                servicio.solicitar(usuarioActual(auth).getId(), citaFormulario);
            } catch (IllegalArgumentException e) {
                errores.reject("citaError", e.getMessage());
            }
        }
        if (errores.hasErrors()) {
            modelo.addAttribute("fechaMinima", LocalDate.now(reloj));
            return "cita-nueva";
        }
        redireccion.addFlashAttribute("exito", "Cita solicitada correctamente.");
        return "redirect:/paciente/citas";
    }

    @PostMapping("/citas/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Authentication auth, RedirectAttributes redireccion) {
        try {
            servicio.cancelar(id, usuarioActual(auth).getId());
            redireccion.addFlashAttribute("exito", "Cita cancelada correctamente.");
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/paciente/citas";
    }
}
