package cr.ac.clinica.controller;

import cr.ac.clinica.model.EstadoCita;
import cr.ac.clinica.model.Rol;
import cr.ac.clinica.repository.UsuarioRepository;
import cr.ac.clinica.service.ServicioCitas;
import cr.ac.clinica.web.CitaAdminFormulario;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.Clock;
import java.time.LocalDate;

@Controller
@RequestMapping("/admin/citas")
public class AdminCitasController {
    private final ServicioCitas servicio;
    private final UsuarioRepository usuarios;
    private final Clock reloj;

    public AdminCitasController(ServicioCitas servicio, UsuarioRepository usuarios, Clock reloj) {
        this.servicio = servicio;
        this.usuarios = usuarios;
        this.reloj = reloj;
    }

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("citas", servicio.listarTodas());
        return "admin/citas";
    }

    @GetMapping("/nueva")
    public String nueva(Model modelo) {
        modelo.addAttribute("citaFormulario", new CitaAdminFormulario());
        prepararFormulario(modelo, null);
        return "admin/formulario-cita";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("citaFormulario", servicio.formularioParaEditar(id));
        prepararFormulario(modelo, id);
        return "admin/formulario-cita";
    }

    @PostMapping("/guardar")
    public String crear(@Valid @ModelAttribute("citaFormulario") CitaAdminFormulario formulario,
                         BindingResult errores, Model modelo, RedirectAttributes redirect) {
        return guardar(null, formulario, errores, modelo, redirect);
    }

    @PostMapping("/guardar/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("citaFormulario") CitaAdminFormulario formulario,
                             BindingResult errores, Model modelo, RedirectAttributes redirect) {
        return guardar(id, formulario, errores, modelo, redirect);
    }

    private String guardar(Long id, CitaAdminFormulario formulario, BindingResult errores,
                           Model modelo, RedirectAttributes redirect) {
        if (!errores.hasErrors()) {
            try {
                servicio.guardarAdministrativa(id, formulario);
            } catch (IllegalArgumentException ex) {
                errores.reject("citaError", ex.getMessage());
            }
        }
        if (errores.hasErrors()) {
            prepararFormulario(modelo, id);
            return "admin/formulario-cita";
        }
        redirect.addFlashAttribute("exito", "Cita guardada correctamente.");
        return "redirect:/admin/citas";
    }

    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            servicio.cancelarAdministrativa(id);
            redirect.addFlashAttribute("exito", "Cita cancelada.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/citas";
    }

    @GetMapping("/agenda")
    public String diaria(@RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha, Model modelo) {
        LocalDate seleccion = fecha == null ? LocalDate.now(reloj) : fecha;
        modelo.addAttribute("fecha", seleccion);
        modelo.addAttribute("citas", servicio.agendaDiaria(seleccion));
        return "admin/agenda";
    }

    @GetMapping("/agenda/semanal")
    public String semanal(@RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha, Model modelo) {
        LocalDate seleccion = fecha == null ? LocalDate.now(reloj) : fecha;
        modelo.addAttribute("fecha", seleccion);
        modelo.addAttribute("citas", servicio.agendaSemanal(seleccion));
        return "admin/agenda-semanal";
    }

    private void prepararFormulario(Model modelo, Long id) {
        modelo.addAttribute("citaId", id);
        modelo.addAttribute("pacientes", usuarios.findByRolOrderByNombreAsc(Rol.PACIENTE));
        modelo.addAttribute("estados", EstadoCita.values());
        modelo.addAttribute("fechaMinima", LocalDate.now(reloj));
    }
}
