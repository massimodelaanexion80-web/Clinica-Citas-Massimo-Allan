package cr.ac.clinica.controller;

import cr.ac.clinica.model.Rol;
import cr.ac.clinica.model.Usuario;
import cr.ac.clinica.repository.UsuarioRepository;
import cr.ac.clinica.web.RegistroFormulario;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AccesoController {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public AccesoController(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @GetMapping("/")
    public String inicio() { return "redirect:/login"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/registro")
    public String registro(Model modelo) {
        modelo.addAttribute("registroFormulario", new RegistroFormulario());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute RegistroFormulario registroFormulario,
                           BindingResult errores) {
        String correo = registroFormulario.getCorreo() == null ? "" : registroFormulario.getCorreo().trim().toLowerCase();
        if (usuarios.existsByCorreo(correo)) {
            errores.rejectValue("correo", "duplicado", "Este correo ya está registrado");
        }
        if (errores.hasErrors()) return "registro";
        try {
            usuarios.save(new Usuario(registroFormulario.getNombre().trim(), correo,
                encoder.encode(registroFormulario.getContrasena()), Rol.PACIENTE));
        } catch (DataIntegrityViolationException e) {
            errores.rejectValue("correo", "duplicado", "Este correo ya está registrado");
            return "registro";
        }
        return "redirect:/login?registrado";
    }
}
